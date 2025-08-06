package com.pinai.rcs.helper;

import cn.hutool.core.date.DateUtil;
import com.pinai.rcs.sequence.Sequence;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class IdGenerator {

    @Autowired
    private Sequence sequence;

    private static final String DATE_TIME_FORMATTER = "yyyyMMddHHmmss";

    @Getter
    @AllArgsConstructor
    static class IdEntity {
        private String sequenceName;
        private int codeLength;
        private String prefix;
    }

    interface IdGeneratorConfig {
        IdEntity ORDER = new IdEntity("order", 6, "");
        IdEntity SUB_ORDER = new IdEntity("sub-order", 8, "");
        IdEntity TRAY_TASK = new IdEntity("tray-task", 6, "T");
        IdEntity TRAY_SUB_TASK = new IdEntity("tray-sub-task", 6, "S");
        IdEntity RFID = new IdEntity("rfid", 8, "R");
        IdEntity ERROR = new IdEntity("error", 6, "E");
        IdEntity ROLE = new IdEntity("role", 6, "");
        IdEntity PERMISSION = new IdEntity("permission", 6, "");
        IdEntity USER = new IdEntity("user", 6, "");
    }

    private static final String AISLE_ID_FORMAT = "%s-%d-%d";

    private String getFixedLengthCode(Long sequence, int length) {
        String code = String.format("%0" + length + "d", sequence);
        if (code.length() > length) {
            return code.substring(code.length() - length);
        }
        return code;
    }

    public String generateAisleId(String cabinetId, Integer x, Integer y) {
        return String.format(AISLE_ID_FORMAT, cabinetId, x, y);
    }

    public String generateOrderId() {
        IdEntity entity = IdGeneratorConfig.ORDER;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + DateUtil.format(new Date(), DATE_TIME_FORMATTER) + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateSubOrderId() {
        IdEntity entity = IdGeneratorConfig.SUB_ORDER;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + DateUtil.format(new Date(), DATE_TIME_FORMATTER) + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateTrayTaskId() {
        IdEntity entity = IdGeneratorConfig.TRAY_TASK;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + DateUtil.format(new Date(), DATE_TIME_FORMATTER) + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateTraySubTaskId() {
        IdEntity entity = IdGeneratorConfig.TRAY_SUB_TASK;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + DateUtil.format(new Date(), DATE_TIME_FORMATTER) + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateRfid() {
        IdEntity entity = IdGeneratorConfig.RFID;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateErrorId() {
        IdEntity entity = IdGeneratorConfig.ERROR;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateRoleId() {
        IdEntity entity = IdGeneratorConfig.ROLE;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generatePermissionId() {
        IdEntity entity = IdGeneratorConfig.PERMISSION;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + getFixedLengthCode(nextValue, entity.getCodeLength());
    }

    public String generateUserId() {
        IdEntity entity = IdGeneratorConfig.USER;
        long nextValue = sequence.nextValue(entity.getSequenceName());
        return entity.prefix + getFixedLengthCode(nextValue, entity.getCodeLength());
    }
}
