package com.example.love_prediction.converter;

import com.example.love_prediction.dao.LoveRecord;
import com.example.love_prediction.dto.LoveRecordDTO;

public class LoveRecordConverter {
    public static LoveRecordDTO convertLoveRecord(LoveRecord loveRecord){
        LoveRecordDTO loveRecordDTO = new LoveRecordDTO();
        loveRecordDTO.setId(loveRecord.getId());
        loveRecordDTO.setPersonA(loveRecord.getPersonA());
        loveRecordDTO.setPersonB(loveRecord.getPersonB());
        loveRecordDTO.setCreatedAt(loveRecord.getCreatedAt());
        return loveRecordDTO;
    }

    public static LoveRecord convertLoveRecord(LoveRecordDTO loveRecordDTO){
        LoveRecord loveRecord = new LoveRecord();
        loveRecord.setPersonA(loveRecordDTO.getPersonA());
        loveRecord.setPersonB(loveRecordDTO.getPersonB());
        loveRecord.setCreatedAt(loveRecordDTO.getCreatedAt());
        return loveRecord;
    }
}
