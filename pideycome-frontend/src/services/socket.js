import { Client } from "@stomp/stompjs";
import SockJS from "sockjs-client";

let client = null;

export const connectSocket = (onMessage) => {
  client = new Client({
    webSocketFactory: () => new SockJS("http://localhost:8080/ws"),
    reconnectDelay: 5000,

    onConnect: () => {
      console.log("✅ WebSocket conectado");
      client.subscribe("/topic/orders", (msg) => {
        onMessage(JSON.parse(msg.body));
      });
    },

    onStompError: (frame) => {
      console.error("❌ Error WS:", frame);
    },

    onWebSocketError: (evt) => {
      console.error("❌ WebSocket Error:", evt);
    },

    onDisconnect: () => {
      console.warn("⚠️ WebSocket desconectado");
    }
  });

  client.activate();
};

export const disconnectSocket = () => {
  if (client) {
    client.deactivate();
    client = null;
  }
};
