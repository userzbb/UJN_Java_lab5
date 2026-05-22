package com.zzb.image.event;

import com.zzb.image.model.FilterParams;
import org.springframework.context.ApplicationEvent;

/**
 * 滤波参数变化事件 —— 由 @EventListener 注解监听
 */
public class FilterParamChangedEvent extends ApplicationEvent {

    private final FilterParams params;

    public FilterParamChangedEvent(Object source, FilterParams params) {
        super(source);
        this.params = params;
    }

    public FilterParams getParams() {
        return params;
    }
}
