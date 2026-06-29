package com.example.controller;

import com.example.common.Result;
import com.example.pojo.Notice;
import com.example.services.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    //管理员分页查看公告通知
    @GetMapping("/list")
    public Result getNoticesByPage(
            @RequestParam(value = "current", defaultValue = "1") Integer current,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {
        return noticeService.getNoticesByPage(current, size);
    }

    //新增
    @PostMapping("/addNotice")
    public Result addNotice(@RequestBody Notice notice) {
        return noticeService.addNotice(notice);
    }

    //修改
    @PostMapping("/updateNotice")
    public Result updateNotice(@RequestBody Notice notice) {
        return noticeService.updateNotice(notice);
    }

    //删除
    @DeleteMapping("/deleteNotice")
    public Result deleteNotice(@RequestParam Integer id) {
        return noticeService.deleteNotice(id);
    }
}
