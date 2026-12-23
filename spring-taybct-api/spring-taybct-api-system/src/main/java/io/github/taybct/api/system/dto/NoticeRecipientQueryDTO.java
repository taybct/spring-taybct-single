package io.github.taybct.api.system.dto;

import java.util.Set;

/**
 * 用户通知接收范围，由当前用户和通知类型字典确定。
 */
public record NoticeRecipientQueryDTO(Long userId, Set<String> noticeTypes) {
}
