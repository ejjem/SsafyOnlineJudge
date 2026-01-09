package com.mvc.mapper;

import com.mvc.domain.notice.Notice;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface NoticeMapper {
    List<Notice> findByType(String type);
    Notice findById(Integer id);
    void insertNotice(Notice notice);
    void updateNotice(Notice notice);
    void deleteNotice(Integer id);
}