package com.petmily.configuration;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AdminAuthorizationInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        if (!requiresAdmin(path)) return true;

        Set<String> adminIds = Arrays.stream(System.getenv().getOrDefault("PETMILY_ADMIN_IDS", "").split(","))
                .map(String::trim)
                .filter(id -> !id.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        HttpSession session = request.getSession(false);
        Object loginId = session == null ? null : session.getAttribute("loginID");
        if (session != null && Boolean.TRUE.equals(session.getAttribute("portfolioDemo"))
                && "admin".equals(loginId)) return true;
        if (loginId instanceof String id && adminIds.contains(id)) return true;

        if (session == null || loginId == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "로그인이 필요합니다.");
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "관리자 권한이 없습니다.");
        }
        return false;
    }

    private boolean requiresAdmin(String path) {
        if (path.startsWith("/api/product/") || path.startsWith("/api/cart/")) return true;

        if (path.equals("/api/user/UserList") || path.startsWith("/api/user/Updatef/")
                || path.equals("/api/user/Userupdate") || path.startsWith("/api/user/UserDelete/")) return true;

        if (path.equals("/api/board/noticeUpdateForm") || path.equals("/api/board/noticeUpdate")
                || path.equals("/api/board/noticeInsertForm") || path.equals("/api/board/noticeDelete")
                || path.equals("/api/board/inquiryPagingList") || path.equals("/api/board/inquiryDetail")
                || path.equals("/api/board/inquiryUpdateForm") || path.equals("/api/board/faqUpdateForm")
                || path.equals("/api/board/faqInsertForm") || path.equals("/api/board/reviewUpdateForm")) return true;

        return path.equals("/api/inquiry/list") || path.startsWith("/api/inquiryDetail/")
                || path.equals("/api/notice/insert") || path.equals("/api/notice/delete")
                || path.equals("/api/inquiry/update") || path.equals("/api/inquiry/updateBoard")
                || path.startsWith("/api/inquiry/delete/") || path.equals("/api/faq/update")
                || path.equals("/api/faq/insert") || path.startsWith("/api/faq/delete/")
                || path.equals("/api/review/updateBoard") || path.equals("/api/review/reply/insert")
                || path.startsWith("/api/review/reply/delete/");
    }
}
