package org.clzql.spring_admin.util;

import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.PropertyNamingStrategy;
import com.zhipu.oapi.ClientV4;
import com.zhipu.oapi.Constants;
import com.zhipu.oapi.service.v4.model.*;
import io.reactivex.Flowable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import io.reactivex.Single;
import org.clzql.spring_admin.dto.ChatCommentMessage;
import org.clzql.spring_admin.dto.ChatExamMessage;
import org.springframework.stereotype.Component;


@Component
public class ZhiPuApiUtil {
    private static final String API_SECRET_KEY ="aae5b8464bb34b7a72cb20de63373f44.iBzdNFQetOwmc7Be";
    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ZhiPuApiUtil.class);



    private static  ClientV4 client = new ClientV4.Builder(API_SECRET_KEY)
            .enableTokenCache()
            .networkConfig(300, 100, 100, 100, TimeUnit.SECONDS)
            .connectionPool(new okhttp3.ConnectionPool(8, 1, TimeUnit.SECONDS))
            .build();

    // 请自定义自己的业务id
    private static final String requestIdTemplate = "522006";

    private static final ObjectMapper mapper = new ObjectMapper();


    public static ObjectMapper defaultObjectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        mapper.setPropertyNamingStrategy(PropertyNamingStrategy.SNAKE_CASE);
        return mapper;
    }
    public static void ZhihuApi(List<ChatMessage> messages, ConcurrentLinkedQueue<String> messageQueue) throws JsonProcessingException {

        String requestId = String.format(requestIdTemplate, System.currentTimeMillis());

        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                .stream(Boolean.TRUE)
                .messages(messages)
                .requestId(requestId)
                .build();
        ModelApiResponse sseModelApiResp = client.invokeModelApi(chatCompletionRequest);
        if (sseModelApiResp.isSuccess()) {
            StringBuilder contentBuilder = new StringBuilder();
            AtomicBoolean isFirst = new AtomicBoolean(true);
             ChatMessageAccumulator chatMessageAccumulator = mapStreamToAccumulator(sseModelApiResp.getFlowable())
                    .doOnNext(accumulator -> {
                        {
                            if (isFirst.getAndSet(false)) {
                                System.out.print("Response: ");
                            }
                            if (accumulator.getDelta() != null && accumulator.getDelta().getTool_calls() != null) {
                                String jsonString = mapper.writeValueAsString(accumulator.getDelta().getTool_calls());
                                System.out.println("tool_calls: " + jsonString);
                            }
                            if (accumulator.getDelta() != null && accumulator.getDelta().getContent() != null) {
                                System.out.print(accumulator.getDelta().getContent());
                                messageQueue.add(accumulator.getDelta().getContent());
                            }
                        }
                    })
                    .doOnComplete(System.out::println)
                    .lastElement()
                    .blockingGet();


            Choice choice = new Choice();
            List<Choice> choices = new ArrayList<>();
            choices.add(choice);
            ModelData data = new ModelData();
            data.setChoices(choices);
            data.setUsage(chatMessageAccumulator.getUsage());
            data.setId(chatMessageAccumulator.getId());
            data.setCreated(chatMessageAccumulator.getCreated());
            data.setRequestId(chatCompletionRequest.getRequestId());
           // data.setContent(contentBuilder.toString()); // 设置累积的内容
            sseModelApiResp.setFlowable(null);
            sseModelApiResp.setData(data);
            logger.info("model output:" + contentBuilder.toString());
        }
        System.out.println("model output:" + JSON.toJSONString(sseModelApiResp));
    }

    public static List<ChatMessage> convertToChatMessages(List<ChatExamMessage> examMessages) {
        List<ChatMessage> messages = new ArrayList<>();

         ChatMessage message = new ChatMessage();
         message.setRole("user"); // 或者根据需求动态设置角色
         message.setContent(createContentFromExamMessage(examMessages));
         messages.add(message);
         return messages;
    }

    // 根据 ChatExamMessage 创建 content 字段
    private static String createContentFromExamMessage(List<ChatExamMessage> examMessages) {
        StringBuilder contentBuilder = new StringBuilder();
        for(ChatExamMessage examMessage : examMessages) {
            contentBuilder.append("题目标识： ").append("questionId:" + examMessage.getQuestionId() + " ").append("questionTypeId: " + examMessage.getQuestionTypeId()).append("\n");
            contentBuilder.append("问题描述: ").append(examMessage.getDescription()).append("\n");

            // 格式化学生的答案
            Map<String, Object> studentAnswer = examMessage.getStudentAnswer();
            contentBuilder.append("学生答案: ").append(studentAnswer.toString()).append("\n");

            // 格式化正确答案
            Map<String, Object> correctAnswer = examMessage.getCorrectAnswer();
            contentBuilder.append("正确答案: ").append(correctAnswer.toString()).append("\n");

            // 格式化得分
            Map<String, Object> score = examMessage.getScore();
            contentBuilder.append("得分: ").append(score.toString());
        }
        String jsonExample = "[\n" +
                "  {\n" +
                "    \"questionTypeId\": 1,\n" +
                "    \"questionId\": 2,\n" +
                "    \"studentDiagnosisScore\": 0,\n" +
                "    \"studentPrescriptionScore\": 0\n" +
                "  },\n" +
                "  {\n" +
                "    \"questionTypeId\": 2,\n" +
                "    \"questionId\": 3,\n" +
                "    \"studentDiagnosisScore\": 0,\n" +
                "    \"studentPrescriptionScore\": 0\n" +
                "  }\n" +
                "]";
        contentBuilder.append("你现在是一名中医专家,请你将学生作答内容与给出的正确答案进行严格的语义分析比对，一定要准确，未作答的一律0分，进行打分，打分区间为[0-题目分数]，请严格按照如下格式仅输出JSON，不要输出Python代码或其他信息，JSON字段使用顿号【、】区隔：格式示例: ").append(jsonExample).append("\n");
        return contentBuilder.toString();
    }
    public static List<ChatMessage> convertToCommentMessages(List<ChatCommentMessage> examMessages){
        List<ChatMessage> messages = new ArrayList<>();

        ChatMessage message = new ChatMessage();
        message.setRole("user"); // 或者根据需求动态设置角色
        message.setContent(createContentFromCommentMessages(examMessages));
        messages.add(message);
        return messages;
    }

    private static String createContentFromCommentMessages(List<ChatCommentMessage> commentMessages) {
        StringBuilder contentBuilder = new StringBuilder();
        for (ChatCommentMessage commentMessage : commentMessages) {
            // 添加题目信息
            contentBuilder.append("题库类型: ").append(commentMessage.getQuestionTypeName()).append("\n");
            contentBuilder.append("题目描述: ").append(commentMessage.getQuestionDetail()).append("\n");

            // 添加学生答案
            contentBuilder.append("学生答案: \n");
            contentBuilder.append("    诊断: ").append(commentMessage.getStudentDiagnosisAnswer()).append("\n");
            contentBuilder.append("    处方: ").append(commentMessage.getStudentPrescriptionAnswer()).append("\n");

            // 添加正确答案
            contentBuilder.append("正确答案: \n");
            contentBuilder.append("    诊断: ").append(commentMessage.getCorrectDiagnosisAnswer()).append("\n");
            contentBuilder.append("    处方: ").append(commentMessage.getCorrectPrescriptionAnswer()).append("\n");

            // 添加得分信息
            contentBuilder.append("得分: \n");
            contentBuilder.append("    学生诊断得分: ").append(commentMessage.getStudentDiagnosisScore()).append("\n");
            contentBuilder.append("    学生处方得分: ").append(commentMessage.getStudentPrescriptionScore()).append("\n");
            contentBuilder.append("    正确诊断得分: ").append(commentMessage.getCorrectDiagnosisScore()).append("\n");
            contentBuilder.append("    正确处方得分: ").append(commentMessage.getCorrectPrescriptionScore()).append("\n");
        }

        String jsonExample = "{\n" +
                "\"comment\": \"整体表现：\\n学生作答态度认真，基本理解了题目要求，答案清晰明了。诊断部分的答案准确率较高，但部分答案中的中医理论需要进一步加强。处方部分对药材的选择略显单一，应用不够丰富，建议加强对经典处方的熟悉。\\n诊断部分：对症状的分析大体准确，能够从多个角度进行思考，体现了扎实的理论基础。个别判断稍有误差，特别是在‘湿热’与‘风湿’的区分上，建议复习相关理论。\\n处方部分：处方内容基本合理，体现了对症下药的原则。然而，部分处方缺乏药材配伍的多样性，尤其在‘解表药’方面选择较为单一。\\n建议：多做中医经典方剂的学习，熟悉不同病症的常用方药，并结合临床实际提高实践能力。练习实际案例，增强临床诊疗的应变能力。\\n评语：整体表现较好，建议在中医理论细节和方剂运用上加强学习。\",\n" +
                "\"masteryOfQuestionBank\": [\n" +
                "  {\n" +
                "    \"questionTypeName\": \"中医内科\",\n" +
                "    \"percent\": 90\n" +
                "  },\n" +
                "  {\n" +
                "    \"questionTypeName\": \"中医外科\",\n" +
                "    \"percent\": 10\n" +
                "  }\n" +
                "]\n" +
                "}";

        contentBuilder.append("你现在是一名中医教学专家，请根据学生答案和题目及其正确答案对学生的作答情况做出评论，同时给出学生对于各个题库的掌握情况(整数)：0-100%。请以如下JSON格式输出，不需要其他说明，JSON字段用顿号【、】区隔：格式示例: ")
                .append(jsonExample)
                .append("\n");

        return contentBuilder.toString();

    }
    /**
     * 异步调用
     */
    public static List<Choice> ZhiPuApiExam(List<ChatExamMessage> messages) {
        String requestId =requestIdTemplate+ UUID.randomUUID();
        List<ChatMessage> chatMessages = convertToChatMessages(messages);
        //System.out.println("提问的数据+ "+chatMessages);
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                .stream(Boolean.FALSE)
                .invokeMethod(Constants.invokeMethodAsync)
                .messages(chatMessages)
                .requestId(requestId)
                .build();

        ModelApiResponse invokeModelApiResp = client.invokeModelApi(chatCompletionRequest);
        String taskStatus = "";
        int getCnt = 0;
        int maxRetries = 40;

        while (!"SUCCESS".equals(taskStatus) && !"FAIL".equals(taskStatus) && getCnt <= maxRetries) {
            try {
                Single<ModelData> resultResponse = client.getChatApiService()
                        .queryAsyncResult(invokeModelApiResp.getData().getId());
                ModelData modelData = resultResponse.blockingGet();
                taskStatus = String.valueOf(modelData.getTaskStatus());
                //System.out.println(modelData);

                if ("SUCCESS".equals(taskStatus)) {
                    return modelData.getChoices();
                }

                TimeUnit.SECONDS.sleep(2);
                getCnt++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Task status check interrupted");
                break;
            } catch (Exception e) {
                System.err.println("Error querying task status: " + e.getMessage());
                break;
            }
        }
        System.err.println("Task status check failed or timed out.");
        return null;
    }


    public static List<Choice> ZhiPuApiComment(List<ChatCommentMessage> messages) {
        String requestId =requestIdTemplate+ UUID.randomUUID();
        List<ChatMessage> chatMessages = convertToCommentMessages(messages);
        System.out.println("提问的数据+ "+chatMessages);
        ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                .model(Constants.ModelChatGLM4)
                .stream(Boolean.FALSE)
                .invokeMethod(Constants.invokeMethodAsync)
                .messages(chatMessages)
                .requestId(requestId)
                .build();

        ModelApiResponse invokeModelApiResp = client.invokeModelApi(chatCompletionRequest);
        String taskStatus = "";
        int getCnt = 0;
        int maxRetries = 40;

        while (!"SUCCESS".equals(taskStatus) && !"FAIL".equals(taskStatus) && getCnt <= maxRetries) {
            try {
                Single<ModelData> resultResponse = client.getChatApiService()
                        .queryAsyncResult(invokeModelApiResp.getData().getId());
                ModelData modelData = resultResponse.blockingGet();
                taskStatus = String.valueOf(modelData.getTaskStatus());
                //System.out.println(modelData);

                if ("SUCCESS".equals(taskStatus)) {
                    System.out.println(modelData.getChoices());
                    return modelData.getChoices();
                }

                TimeUnit.SECONDS.sleep(2);
                getCnt++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Task status check interrupted");
                break;
            } catch (Exception e) {
                System.err.println("Error querying task status: " + e.getMessage());
                break;
            }
        }
        System.err.println("Task status check failed or timed out.");
        return null;
    }

    public static Flowable<ChatMessageAccumulator> mapStreamToAccumulator(Flowable<ModelData> flowable) {
        return flowable.map(chunk -> {
            return new ChatMessageAccumulator(chunk.getChoices().get(0).getDelta(), null, chunk.getChoices().get(0), chunk.getUsage(), chunk.getCreated(), chunk.getId());
        });
    }
}