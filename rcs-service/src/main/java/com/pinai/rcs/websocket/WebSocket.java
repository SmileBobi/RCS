package com.pinai.rcs.websocket;

import com.pinai.rcs.constant.ShowEnum;
import com.pinai.rcs.constant.VehicleType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.websocket.*;
import javax.websocket.server.ServerEndpoint;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
@ServerEndpoint("/monitorServer.do")//此注解相当于设置访问URL
@Slf4j
public class WebSocket {
    /**
     * 静态变量，用来记录当前在线连接数。应该把它设计成线程安全的。
     */
    private static int onlineCount = 0;

    /**
     * concurrent包的线程安全Set，用来存放每个AGV客户端对应的MyWebSocket对象。
     */
    public static CopyOnWriteArraySet<WebSocket> AGVWebSockets =new CopyOnWriteArraySet<>();

    /**
     * concurrent包的线程安全Set，用来存放每个AMR客户端对应的MyWebSocket对象。
     */
    public static CopyOnWriteArraySet<WebSocket> AMRWebSockets =new CopyOnWriteArraySet<>();

    /**
     * 是否开启路径提示
     */
    public static boolean isShow = false;

    /**
     * 与某个客户端的连接会话，需要通过它来给客户端发送数据
     */
    private Session session;


    public static Set<Session> sessionSet = new HashSet<>();

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session) {
        this.session = session;
        log.info("本次回话的session"+session.getId());
        //webSockets.add(this);
        sessionSet.add(session);

        log.info("有新连接加入！当前连接数为" + getOnlineCount());
        try {
            sendMessage("连接已建立");
        } catch (IOException e) {
            log.info("IO异常");
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(Session session)throws Exception {
        if (session.isOpen()) {
            session.close();
        }
        //从set中删除
//        webSockets.remove(this);
        AGVWebSockets.remove(this);
        AMRWebSockets.remove(this);
        //在线数减1
        subOnlineCount();
        log.info("有一连接关闭！当前连接数为" + getOnlineCount());
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message){
        log.info("来自客户端的消息:"+message);
        if(VehicleType.AGV.equals(message)){
            AGVWebSockets.add(this);

            /**当前连接数加1*/
            addOnlineCount();
        }else if(VehicleType.AMR.equals(message)){
            AMRWebSockets.add(this);

            /**当前连接数加1*/
            addOnlineCount();
        }
        if(ShowEnum.DISPLAY.getType().equals(message)){
            isShow = true;
        }else if(ShowEnum.CLOSE.getType().equals(message)) {
            isShow = false;
        }
    }

    /**
     * 群发自定义消息
     * @param message
     */
    public static void sendAllMessage(String type,String message) {
        CopyOnWriteArraySet<WebSocket> webSockets = null;
        if(VehicleType.AGV.equals(type)){
            webSockets = AGVWebSockets;
        }else if(VehicleType.AMR.equals(type)){
            webSockets = AMRWebSockets;
        }

        for(WebSocket webSocket : webSockets) {
            //log.debug("【websocket消息】广播消息:"+message);
            try {
                webSocket.sendMessage(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void sendMessage(String message
    ) throws IOException {
        synchronized (session) {
            getSession().getBasicRemote().sendText(message);
        }
    }

    @OnError
    public void onError(Session session, Throwable e) {
        log.info("发生错误");
        e.printStackTrace();
    }



    public Session getSession() {
        return session;
    }

    public static synchronized int getOnlineCount() {
        return onlineCount;
    }

    public static synchronized void addOnlineCount() {
        WebSocket.onlineCount++;
    }

    public static synchronized void subOnlineCount() {
        WebSocket.onlineCount--;
    }
}