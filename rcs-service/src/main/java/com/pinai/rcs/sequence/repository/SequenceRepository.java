package com.pinai.rcs.sequence.repository;

public interface SequenceRepository {

    Long selectCurrentValue(String name);

    boolean insert(String name);

    boolean updateCurrentValue(String name, Long oldValue, Long newValue);

}
