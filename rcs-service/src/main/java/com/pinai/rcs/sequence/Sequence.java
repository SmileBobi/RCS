package com.pinai.rcs.sequence;


import com.pinai.rcs.sequence.exception.SequenceException;

public interface Sequence {

    long nextValue(String name) throws SequenceException;

}
