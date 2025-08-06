package com.pinai.rcs.common.listener;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 事务监听器，通过发布事件来注册
 */
@Component
public class TransactionListener {

    @TransactionalEventListener(fallbackExecution = true)
    public void afterCommit(CommitFunction function) {
        function.afterCommit();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_ROLLBACK, fallbackExecution = true)
    public void afterRollBack(RollBackFunction function) {
        function.afterRollBack();
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMPLETION, fallbackExecution = true)
    public void afterComplete(CompleteFunction function) {
        function.afterComplete();
    }

    @FunctionalInterface
    public interface CommitFunction {
        /**
         * 用于事务提交后处理
         */
        void afterCommit();
    }

    @FunctionalInterface
    public interface CompleteFunction {
        /**
         * 用于事务执行成功后处理
         */
        void afterComplete();
    }

    @FunctionalInterface
    public interface RollBackFunction {
        /**
         * 用于事务回滚后处理
         */
        void afterRollBack();
    }

}
