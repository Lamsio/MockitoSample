package com.tommy.springboot4feature;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Mockito 常用功能演示
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Mockito 完整範例")
class Springboot4FeatureApplicationTests {

    // ===== 1. 基本 Mock =====

    @Mock
    List<String> mockList;

    // ===== 2. Spy（部分 Mock，保留真實行為）=====

    @Spy
    List<String> spyList = new ArrayList<>();

    // ===== 3. InjectMocks（自動注入，見下方範例）=====

    @InjectMocks
    UserService userService;

    // ---------- 範例用到的類別 ----------

    static class UserService {
        private final UserDao userDao;

        UserService(UserDao userDao) {
            this.userDao = userDao;
        }

        String getUserName(long id) {
            return userDao.findNameById(id);
        }
    }

    interface UserDao {
        String findNameById(long id);
    }

    @Mock
    UserDao userDao;

    // ==============================
    //           測試方法
    // ==============================

    // --- 1. 基本 Mock + Stub（模擬回傳值）---
    @Test
    @DisplayName("1. when().thenReturn() - 模擬方法回傳值")
    void testStubbing() {
        when(mockList.get(0)).thenReturn("第一個");
        when(mockList.size()).thenReturn(99);

        assertEquals("第一個", mockList.get(0));
        assertEquals(99, mockList.size());
    }

    // --- 2. Stub 多個回傳值（遞進）---
    @Test
    @DisplayName("2. 多次回傳值 - 每次呼叫依序回傳不同結果")
    void testMultipleReturnValues() {
        when(mockList.get(anyInt())).thenReturn("第一次", "第二次", "第三次");

        assertEquals("第一次", mockList.get(0));
        assertEquals("第二次", mockList.get(1));
        assertEquals("第三次", mockList.get(2));
        assertEquals("第三次", mockList.get(3)); // 超出的使用最後一個
    }

    // --- 3. Void 方法 Stub（doNothing / doThrow）---
    @Test
    @DisplayName("3. Void 方法 - doNothing() 和 doThrow()")
    void testVoidMethod() {
        doNothing().when(mockList).clear();
        mockList.clear();
        verify(mockList).clear();
    }

    // --- 4. 驗證方法被呼叫（verify）---
    @Test
    @DisplayName("4. verify() - 驗證方法是否被呼叫")
    void testVerify() {
        mockList.add("蘋果");
        mockList.add("香蕉");

        verify(mockList).add("蘋果");       // 驗證 add("蘋果") 被呼叫過
        verify(mockList, times(1)).add("蘋果");  // 精確次數
        verify(mockList, atLeastOnce()).add("香蕉");
    }

    // --- 5. 驗證呼叫次數（times / never / atLeast / atMost）---
    @Test
    @DisplayName("5. 驗證呼叫次數 - times / never / atLeast / atMost")
    void testVerifyCallCount() {
        mockList.add("a");
        mockList.add("a");
        mockList.add("a");

        verify(mockList, times(3)).add("a");       // 剛好 3 次
        verify(mockList, atLeast(2)).add("a");      // 至少 2 次
        verify(mockList, atMost(5)).add("a");       // 至多 5 次
        verify(mockList, never()).add("b");         // 從未呼叫過
    }

    // --- 6. Argument Matcher（參數匹配器）---
    @Test
    @DisplayName("6. anyInt() / eq() - 匹配任意參數或特定值")
    void testArgumentMatcher() {
        when(mockList.get(anyInt())).thenReturn("任一位置");
        when(mockList.contains(eq("蘋果"))).thenReturn(true);

        assertEquals("任一位置", mockList.get(100));
        assertEquals(true, mockList.contains("蘋果"));
        assertEquals(false, mockList.contains("鳳梨"));
    }

    // --- 7. Spy（監控真實物件，仍保留原本行為）---
    @Test
    @DisplayName("7. Spy - 部分模擬，保留真實方法行為")
    void testSpy() {
        spyList.add("真實元素");
        spyList.add("真實元素2");

        // Spy 預設會呼叫真實方法，這裡覆蓋特定行為
        when(spyList.size()).thenReturn(999);

        assertEquals("真實元素", spyList.get(0));
        assertEquals(999, spyList.size()); // 被 Stub，覆蓋了真實行為
        assertEquals(2, spyList.size());   // 若不 Stub，就是真實值
    }

    // --- 8. 模擬拋出異常（thenThrow）---
    @Test
    @DisplayName("8. thenThrow() - 模擬方法拋出異常")
    void testThrowException() {
        when(mockList.get(0)).thenThrow(new RuntimeException("故意拋出異常"));

        assertThrows(RuntimeException.class, () -> mockList.get(0));
    }

    // --- 9. @InjectMocks（自動注入 mock 到被測試類別）---
    @Test
    @DisplayName("9. @InjectMocks - 自動注入依賴")
    void testInjectMocks() {
        when(userDao.findNameById(1L)).thenReturn("小明");

        String name = userService.getUserName(1L);

        assertEquals("小明", name);
        verify(userDao).findNameById(1L);
    }

    // --- 10. Answer（動態回傳值）---
    @Test
    @DisplayName("10. thenAnswer() - 根據參數動態決定回傳值")
    void testAnswer() {
        when(mockList.get(anyInt())).thenAnswer(invocation -> {
            int index = invocation.getArgument(0);
            return "索引 " + index + " 的值";
        });

        assertEquals("索引 5 的值", mockList.get(5));
        assertEquals("索引 99 的值", mockList.get(99));
    }

    // --- 11. Reset Mock ---
    @Test
    @DisplayName("11. reset() - 重置 Mock，清除所有Stub和呼叫記錄")
    void testReset() {
        when(mockList.size()).thenReturn(100);
        assertEquals(100, mockList.size());

        reset(mockList); // 重置後，Stub 消失

        assertEquals(0, mockList.size()); // ArrayList 預設行為
    }

    // --- 12. verifyNoMoreInteractions（確認沒有其他互動）---
    @Test
    @DisplayName("12. verifyNoMoreInteractions() - 確認不再有其他互動")
    void testNoMoreInteractions() {
        mockList.add("只呼叫一次");
        verify(mockList).add("只呼叫一次");
        verifyNoMoreInteractions(mockList);
    }
}
