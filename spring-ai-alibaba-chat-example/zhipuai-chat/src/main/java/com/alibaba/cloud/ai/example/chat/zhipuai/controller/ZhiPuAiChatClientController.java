/*
 * Copyright 2024-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.alibaba.cloud.ai.example.chat.zhipuai.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author YunLong
 * @title ZhiPuAiChatClientController
 * @description
 * @date 2025/1/13
 */
@RestController
@RequestMapping("/zhipuai/chat-client")
public class ZhiPuAiChatClientController {

	private static final String DEFAULT_PROMPT = "你好，介绍下你自己！";

	public record ChatRequest(String message, String conversationId) {
	}

	private final ChatClient zhipuAiChatClient;

	private final ChatModel chatModel;

	public ZhiPuAiChatClientController(ChatModel chatModel) {

		this.chatModel = chatModel;

		// 构造时，可以设置 ChatClient 的参数
		// {@link org.springframework.ai.chat.client.ChatClient};
		this.zhipuAiChatClient = ChatClient.builder(chatModel)
				// 实现 Chat Memory 的 Advisor
				// 在使用 Chat Memory 时，需要指定对话 ID，以便 Spring AI 处理上下文。
				.defaultAdvisors(
						MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build()
				)
				// 实现 Logger 的 Advisor
				.defaultAdvisors(
						new SimpleLoggerAdvisor()
				)
				// 设置 ChatClient 中 ChatModel 的 Options 参数
				.defaultOptions(
						ZhiPuAiChatOptions.builder()
								.topP(0.7)
								.build()
				)
				.build();
	}

	// 也可以使用如下的方式注入 ChatClient
	// public OpenAIChatClientController(ChatClient.Builder chatClientBuilder) {
	//
	//  	this.openAiChatClient = chatClientBuilder.build();
	// }

	/**
	 * ChatClient 简单调用
	 */
	@GetMapping("/simple/chat")
	public String simpleChat() {

		return zhipuAiChatClient.prompt(DEFAULT_PROMPT).call().content();
	}

	/**
	 * ChatClient 流式调用
	 */
	@GetMapping("/stream/chat")
	public Flux<String> streamChat(HttpServletResponse response) {

		response.setCharacterEncoding("UTF-8");
		return zhipuAiChatClient.prompt(DEFAULT_PROMPT).stream().content();
	}

	/**
	 * 浏览器聊天页面：多轮对话（非流式）。
	 */
	@PostMapping("/chat")
	public String chat(@RequestBody ChatRequest request) {

		return zhipuAiChatClient.prompt(normalizeMessage(request.message()))
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, normalizeConversationId(request.conversationId())))
				.call()
				.content();
	}

	/**
	 * 浏览器聊天页面：多轮对话（流式）。
	 */
	@PostMapping(value = "/chat/stream", produces = MediaType.TEXT_PLAIN_VALUE)
	public Flux<String> chatStream(@RequestBody ChatRequest request, HttpServletResponse response) {

		response.setCharacterEncoding("UTF-8");
		return zhipuAiChatClient.prompt(normalizeMessage(request.message()))
				.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, normalizeConversationId(request.conversationId())))
				.stream()
				.content();
	}

	private String normalizeMessage(String message) {

		if (message == null || message.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "message 不能为空");
		}
		return message.trim();
	}

	private String normalizeConversationId(String conversationId) {

		if (conversationId == null || conversationId.isBlank()) {
			return "default";
		}
		return conversationId.trim();
	}

}
