package pl.pingsimulator;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;

import java.util.concurrent.TimeUnit;

public class LatencyHandler extends ChannelDuplexHandler {
    private static volatile boolean enabled = false;
    private static volatile int targetPing = 400;

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static int getTargetPing() {
        return targetPing;
    }

    public static void setTargetPing(int value) {
        targetPing = Math.max(300, Math.min(500, value));
    }

    private long delayMillis() {
        // The selected value represents approximate added round-trip latency.
        return targetPing / 2L;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) {
        if (!enabled) {
            ctx.fireChannelRead(msg);
            return;
        }

        ctx.executor().schedule(
                () -> ctx.fireChannelRead(msg),
                delayMillis(),
                TimeUnit.MILLISECONDS
        );
    }

    @Override
    public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) {
        if (!enabled) {
            ctx.write(msg, promise);
            return;
        }

        ctx.executor().schedule(() -> {
            if (ctx.channel().isActive()) {
                ctx.write(msg, promise);
                ctx.flush();
            } else {
                promise.tryFailure(new IllegalStateException("Connection closed before delayed packet was sent"));
            }
        }, delayMillis(), TimeUnit.MILLISECONDS);
    }
}
