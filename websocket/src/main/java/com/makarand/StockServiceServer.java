package com.makarand;

import org.eclipse.jetty.ee10.servlet.DefaultServlet;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.websocket.jakarta.server.config.JakartaWebSocketServletContainerInitializer;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.util.resource.ResourceFactory;

public class StockServiceServer {
    public static void main(String[] args) throws Exception {
        Server server = new Server();
        ServerConnector connector = new ServerConnector(server);
        connector.setPort(8090);
        server.addConnector(connector);

        ServletContextHandler context = new ServletContextHandler("/");
        
        // Serve static files from src/main/resources/static
        String resourceBase = StockServiceServer.class.getClassLoader()
                                .getResource("static/index.html")
                                .toExternalForm()
                                .replace("/index.html", "/");
        
        context.setBaseResource(ResourceFactory.of(context).newResource(resourceBase));
        context.addServlet(DefaultServlet.class, "/");

        // Initialize Jakarta WebSockets for this context
        JakartaWebSocketServletContainerInitializer.configure(context, (servletContext, container) -> {
            container.setDefaultMaxTextMessageBufferSize(65535);
            container.addEndpoint(StockServiceWebSocket.class);
        });

        server.setHandler(context);

        server.start();
        System.out.println("Server started!");
        System.out.println("Open this in your browser: http://localhost:8090/");
        server.join();
    }
}
