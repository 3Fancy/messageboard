package com.demo.chat.vo;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class MessageVO {
        private Long id;
        private String content;
        private Long parentId;
        private LocalDateTime createTime;
        private List<MessageVO> children = new ArrayList<>();
    }
