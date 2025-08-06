package com.pinai.rcs.common.processor;

import com.pinai.rcs.common.function.InnerFunction;
import com.pinai.rcs.common.listener.TransactionListener;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;
import org.springframework.stereotype.Component;

/**
 * 在事务上下文中的逻辑延迟到事务提交之后执行，来避免由于事务未提交产生的问题
 */
@Component
public class TransactionPostProcessor implements ApplicationEventPublisherAware {

    private ApplicationEventPublisher publisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.publisher = applicationEventPublisher;
    }

    public void afterCommit(InnerFunction innerFunction) {
        publisher.publishEvent((TransactionListener.CommitFunction) innerFunction::doIt);
    }

    public void afterRollBack(InnerFunction innerFunction) {
        publisher.publishEvent((TransactionListener.RollBackFunction) innerFunction::doIt);
    }

    public void afterComplete(InnerFunction innerFunction) {
        publisher.publishEvent((TransactionListener.CompleteFunction) innerFunction::doIt);
    }

}
