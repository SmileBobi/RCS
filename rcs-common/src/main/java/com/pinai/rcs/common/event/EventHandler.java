package com.pinai.rcs.common.event;

import com.google.common.eventbus.Subscribe;

public interface EventHandler<T> {

    @Subscribe
    boolean process(T data);

}
