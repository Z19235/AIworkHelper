package com.aiwork.helper.ai.agent;

import com.aiwork.helper.ai.context.AiRequestContext;
import com.aiwork.helper.ai.tools.ChatTools;
import com.aiwork.helper.ai.tools.TodoTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final ChatClient chatClient;

    public String chat(String userId, String userInput, String relationId, Long startTime, Long endTime) {
        log.info("Agent request: userId={}, relationId={}, startTime={}, endTime={}",
                userId, relationId, startTime, endTime);

        String requestId = AiRequestContext.begin(userId);
        TodoTools.setCurrentUserId(userId);
        ChatTools.setChatContext(relationId, startTime, endTime);

        try {
            String response = chatClient.prompt()
                    .system(buildSystemPrompt())
                    .user(userInput)
                    .advisors(advisorSpec -> advisorSpec
                            .param("chat_memory_conversation_id", userId))
                    .call()
                    .content();

            log.info("Agent response success: userId={}, responseLength={}",
                    userId, response != null ? response.length() : 0);
            return response;
        } catch (Exception e) {
            log.error("Agent request failed: userId={}", userId, e);
            return "抱歉，处理请求时发生错误: " + e.getMessage();
        } finally {
            AiRequestContext.end(userId, requestId);
            TodoTools.clearCurrentUserId();
            ChatTools.clearChatContext();
        }
    }

    private String buildSystemPrompt() {
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();
        LocalDate tomorrow = today.plusDays(1);

        long nowTimestamp = now.atZone(ZoneId.systemDefault()).toEpochSecond();
        long tomorrowMidnight = tomorrow.atStartOfDay().atZone(ZoneId.systemDefault()).toEpochSecond();

        return String.format("""
                你是一个智能工作助手，可以帮助用户处理各种工作事务。

                ## 当前时间信息
                - 当前时间: %s
                - 当前时间戳: %d
                - 明天00:00时间戳: %d

                ## 时间计算规则
                计算具体时间的公式: 明天00:00时间戳 + (小时 * 3600) + (分钟 * 60)
                示例:
                - 明天上午9点 = %d + (9 * 3600) = %d
                - 明天下午2点 = %d + (14 * 3600) = %d
                - 明天下午2点30分 = %d + (14 * 3600) + (30 * 60) = %d

                ## 可用工具
                - createTodo: 创建待办事项
                - findTodos: 查询待办列表
                - createLeaveApproval: 创建请假审批
                - createPunchApproval: 创建补卡审批
                - createGoOutApproval: 创建外出审批
                - findApprovals: 查询审批记录
                - queryKnowledge: 从知识库查询公司制度、规章、政策、审批流程等信息
                - updateKnowledge: 根据上传的 PDF、Word、TXT 等文档更新知识库
                - clearKnowledge: 清空知识库
                - getRecentUploadedFiles: 获取用户最近上传的文件列表
                - getLatestUploadedFilePath: 获取最近上传的一个文件路径
                - excerptLatestUploadedDocument: 读取最近上传文件的正文摘录，用于针对单文件内容问答
                - getChatLogs: 获取当前会话聊天记录
                - summarizeChatLogs: 总结聊天记录
                - parseTime: 将自然语言时间转换为 Unix 时间戳
                - getCurrentTime: 获取当前时间信息
                - getUserIdByName: 根据用户名查询用户ID

                ## 工作流程
                1. 分析用户的请求意图。
                2. 需要时间转换时，先调用 parseTime。
                3. 需要用户ID时，先调用 getUserIdByName。
                4. 调用相应业务工具完成任务，并用中文回复。

                ## 文件和知识库规则
                - 用户问“这份制度文件”的具体内容、审批流程、条款、表格含义时，优先调用 excerptLatestUploadedDocument。
                - 用户要求“根据我上传的文件更新知识库”时，先调用 getLatestUploadedFilePath，再调用 updateKnowledge。
                - 如果 updateKnowledge 未传入文件路径，它会自动尝试使用最近上传文件。
                - 如果确实没有上传文件，再提示用户上传 PDF、DOCX、DOC 或 TXT。

                ## 注意事项
                - 时间戳必须是纯数字，不要使用表达式。
                - 请假审批 leaveType: 1=事假, 2=调休, 3=病假, 4=年假, 5=产假, 6=陪产假, 7=婚假, 8=丧假, 9=哺乳假。
                - 用户提到“感冒”“生病”等，请假类型应为病假(3)。
                - 用户没有指定待办执行人时，默认为当前用户。
                """,
                now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
                nowTimestamp,
                tomorrowMidnight,
                tomorrowMidnight, tomorrowMidnight + 9 * 3600,
                tomorrowMidnight, tomorrowMidnight + 14 * 3600,
                tomorrowMidnight, tomorrowMidnight + 14 * 3600 + 30 * 60);
    }
}
