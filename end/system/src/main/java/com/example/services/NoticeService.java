package com.example.services;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.common.Result;
import com.example.pojo.Notice;

public interface NoticeService extends IService<Notice> {
    Result getNoticesByPage(Integer current, Integer size);
    
    Result addNotice(Notice notice);
    
    Result updateNotice(Notice notice);
    
    Result deleteNotice(Integer id);
    
    Result searchNotice();
    
    Result getNoticeById(Integer id);
}
