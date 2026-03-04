package com.makarand;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@ServerEndpoint("/stocks")
public class StockServiceWebSocket {

  private Session session;
  private final ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);

  @OnOpen
  public void handleConnect(Session session) {
    this.session = session;
    System.out.println("Connected: " + session.getId());
  }

  @OnClose
  public void handleClose(Session session, jakarta.websocket.CloseReason closeReason) {
    System.out.println("Connection closed: " + session.getId() + " reason=" + closeReason.getReasonPhrase());
    shutdownExecutor();
  }

  @OnMessage
  public void handleMessage(String message) {
    System.out.println("Received message: " + message);
    switch (message.toLowerCase()) {
      case "start":
        send("Stock service started!");
        executor.scheduleAtFixedRate(() -> send(StockService.getStockInfo()), 0, 5,
            TimeUnit.SECONDS);
        break;
      case "stop":
        this.stop();
        break;
      default:
        send("Unknown command: " + message + ". Use 'start' or 'stop'.");
    }
  }

  @OnError
  public void handleError(Throwable error) {
    System.err.println("Error on session " + (session != null ? session.getId() : "unknown"));
    error.printStackTrace();
    shutdownExecutor();
  }

  private void send(String message) {
    try {
      if (session != null && session.isOpen()) {
        session.getBasicRemote().sendText(message);
      }
    } catch (IOException e) {
      System.err.println("Failed to send message: " + e.getMessage());
    }
  }

  private void stop() {
    try {
      if (session != null && session.isOpen()) {
        session.close();
      }
    } catch (IOException e) {
      e.printStackTrace();
    } finally {
      shutdownExecutor();
    }
  }

  private void shutdownExecutor() {
    executor.shutdown();
    try {
      if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
        executor.shutdownNow();
      }
    } catch (InterruptedException e) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }
}
