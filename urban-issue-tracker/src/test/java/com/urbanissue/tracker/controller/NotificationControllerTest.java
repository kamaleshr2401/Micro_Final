package com.urbanissue.tracker.controller;

import com.urbanissue.tracker.entity.Notification;
import com.urbanissue.tracker.entity.User;
import com.urbanissue.tracker.security.JwtAuthenticationFilter;
import com.urbanissue.tracker.service.impl.NotificationServiceImpl;
import com.urbanissue.tracker.util.SecurityUtils;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
@AutoConfigureMockMvc(addFilters = false)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationServiceImpl notificationService;

    @MockBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getAllNotifications_Returns200() throws Exception {

        User user = new User();
        user.setId(100L);

        Notification notification = Notification.builder()
                .user(user)
                .message("Issue has been resolved")
                .isRead(false)
                .issueId(10L)
                .build();

        try (MockedStatic<SecurityUtils> mocked =
                     Mockito.mockStatic(SecurityUtils.class)) {

            mocked.when(SecurityUtils::getCurrentUserId)
                    .thenReturn(100L);

            when(notificationService.getNotifications(100L))
                    .thenReturn(List.of(notification));

            mockMvc.perform(get("/api/notifications"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.message")
                            .value("Notifications fetched"))
                    .andExpect(jsonPath("$.data[0].message")
                            .value("Issue has been resolved"))
                    .andExpect(jsonPath("$.data[0].isRead")
                            .value(false));
        }
    }
}