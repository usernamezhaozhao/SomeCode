//package com.qi.controller;
//
//
//import com.qi.utils.websocket.OnlineCountWebSocketHandler;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//public class OnlineController {
//
//    @GetMapping("/api/online/count")
//    public int getOnlineCount() {
//        return OnlineCountWebSocketHandler.getSessionsSize(); // 需要给 handler 加一个静态方法
//    }
//
//    @GetMapping("/health")
//    public int health() {
//        return 1;
//    }
//}