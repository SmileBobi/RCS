package com.pinai.rcs.job.component;

import com.pinai.rcs.entity.db.VehicleCurrent;
import com.pinai.rcs.service.WebSocketServer;
import com.pinai.rcs.websocket.WebSocket;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class VehicleTestTask {

    @Autowired
    private WebSocketServer webSocketServer;

//    private List<VehicleCurrent> vehicleCurrents = new ArrayList<>();

    private int x = 12000;
    private int y = 10000;
    private int angle = 9000;
    private String shId = null;

    private VehicleCurrent v = new VehicleCurrent();
    private int speed = 100;

    /**
     * AGV小车测试
     * 200毫秒测试一次
     */
//    @Scheduled(fixedDelay = 200)
//    private void test() {
//        if(WebSocket.webSockets.size()>0){
//            //有运行中的地图
//            if(webSocketServer.IsMapEnable()){
//                v = new VehicleCurrent();
//                v.setVehicleId("b6d2fc72ded04a9c8db8efca76d679d7");
//                v.setPointId(0000001);
//                v.setX(x);
//                v.setY(y);
//                v.setAngle(angle);
//                v.setShelfId(shId);
//
////                vehicleCurrents.add(v);
//                webSocketServer.GetRealTimeData(v);
//
//                if(y < 11500 && x == 12000 && angle == 9000){//上移
//                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
//                    y+=speed;
//                }
//                if(y == 11500 && x == 12000 && angle==9000 ){//右转
//                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
//                    x+=speed;
//                    angle = 0;
//                }
//                if(y == 11500 && x < 16000 && angle==0 ){//右移
//                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
//                    x+=speed;
//                }
//                if(y == 11500 && x == 16000 && angle == 0){//左转
//                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
//                    x = 12000;
//                    y = 10000;
//                    angle = 9000;
////                    angle = 0;
//                }
////                if(y > 22000 && x ==24000 && angle == 0){//上移
////                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
////                    angle = 0;
////                    y+=speed;
////                }
////                if(y == 52500 && angle == 0){//后退
////                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
////                    y-=speed;
////                    angle = 18000;
////                }
////                if(y > 22000 && x == 24000 && angle == 18000){//后退
////                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
////                    y-=speed;
////                }
////                if(y == 22000 && x == 24000 && angle == 18000){//左转
////                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
////                    x-=speed;
////                    angle = -9000;
////                    shId = null;
////                }
////                if(y == 22000 && x < 24000 && angle==-9000){
////                    System.out.println("y > 12000 && x ==14000:x="+x+",y="+y);
////                    y-=speed;
////                    angle = -18000;
////                    shId = null;
////                }
//            }
//        }
//    }
}
