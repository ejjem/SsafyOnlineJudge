package com.mvc.service;

import com.mvc.domain.notice.Notice;
import com.mvc.domain.user.User;
import com.mvc.domain.user.UserRole;
import com.mvc.dto.NoticeResponse;
import com.mvc.exception.ApiException;
import com.mvc.mapper.NoticeMapper;
import com.mvc.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NoticeService {
    private final NoticeMapper noticeMapper;
    private final UserMapper userMapper; // 유저 정보를 가져오기 위해 주입

    public NoticeResponse getNotice(String type) {
        List<Notice> notices = noticeMapper.findByType(type);
        if (notices.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "공지가 없습니다.");
        }

        // 가장 최근 공지의 제목과 내용 반환
        return new NoticeResponse(notices.get(0).getTitle(), notices.get(0).getContent());
    }

    @Transactional
    public void saveNotice(Long userId, Notice notice) {
        // 1. 유저 정보 조회
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다.");
        }

        // 2. 권한 확인 (User 객체의 user_role 필드 확인)
        if (!UserRole.ADMIN.equals(user.getUserRole())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "공지사항 수정 권한이 없습니다.");
        }

        // 3. 작성자 ID 설정 및 저장/수정
        notice.setAuthorId(userId); // DB 타입이 INT면 형변환

        if (notice.getId() == null) {
            noticeMapper.insertNotice(notice);
        } else {
            noticeMapper.updateNotice(notice);
        }
    }
}