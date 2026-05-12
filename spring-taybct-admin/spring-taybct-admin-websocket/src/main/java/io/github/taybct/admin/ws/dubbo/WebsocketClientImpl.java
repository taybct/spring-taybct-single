package io.github.taybct.admin.ws.dubbo;

import com.alibaba.fastjson2.JSONObject;
import io.github.taybct.admin.ws.handle.WebSocketHandler;
import io.github.taybct.api.system.feign.IWebSocketClient;
import io.github.taybct.tool.core.result.R;
import io.github.taybct.tool.core.websocket.support.WSR;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;

/**
 * <pre>
 * 消息通知接口实现
 * </pre>
 *
 * @author XiJieYin
 * @since 2025/8/21 18:11
 */
@RequiredArgsConstructor
@AutoConfiguration
public class WebsocketClientImpl implements IWebSocketClient {

    final WebSocketHandler webSocketHandler;

    @Override
    public R<?> sendCurrentUserMessage(String message) {
        return webSocketHandler.sendCurrentUserMessage(message) ? R.ok("发送成功") : R.fail("发送失败");
    }

    @Override
    public R<?> sendMessage(String message) {
        WSR<?> wsr = JSONObject.parseObject(message, WSR.class);
        return webSocketHandler.sendMessage(wsr) ? R.ok("发送成功") : R.fail("发送失败");
    }

    @Override
    public R<?> sendAllMessage(String message) {
        WSR<?> wsr = JSONObject.parseObject(message, WSR.class);
        return webSocketHandler.sendAllMessage(wsr) ? R.ok("发送成功") : R.fail("发送失败");
    }
}
