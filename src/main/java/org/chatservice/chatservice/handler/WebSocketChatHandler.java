package org.chatservice.chatservice.handler;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class WebSocketChatHandler extends TextWebSocketHandler {


	final Map<String, WebSocketSession> webSocketSessionMap = new ConcurrentHashMap<>();

	// 웹소캣 클라이언트가 서버로 연결된 후 실행되는 코드들을 작성
	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws Exception {
		log.info("{} connected", session.getId());

		this.webSocketSessionMap.put(session.getId(), session);
	}

	// 웹 소캣 클라이언트에서 메시지가 왔을때 그 메시지들을 처리하는 로직을 구현
	@Override
	public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {

		log.info("{} sent {} ", session.getId(), message.getPayload());

		// 어떤 클라이언트에서 온 메시지를 다른 클라이언트들로 전달하는 로직
		// 특정 세션에서 온 메시지를 세션 맵에 담겨져 있는 다른 클라이언트들에게 전달해주는 로직
		this.webSocketSessionMap.values().forEach(
			webSocketSession -> {
				try {
					webSocketSession.sendMessage(message);
				} catch (IOException e){
					throw new RuntimeException(e);
				}
			}
		);

	}

	// 서버에 접속해 있던 클라이언트가 접속을 끊었을때 처리하는 로직을 구현
	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
		log.info("{} disconnected", session.getId());

		this.webSocketSessionMap.remove(session.getId());
	}
}
