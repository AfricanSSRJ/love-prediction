package com.example.love_prediction.service;

import com.example.love_prediction.dto.LoveRecordDTO;

import java.util.Map;

public interface LoveRecordService {
    LoveRecordDTO getLoveRecordById(long id);

    Long addNewLoveRecord(LoveRecordDTO loveRecordDTO);

    void deleteLoveRecordById(long id);

    LoveRecordDTO updateLoveRecordById(long id, String personA, String personB);

    void deleteLoveRecordByPersons(String personA, String personB);

    String processNames(String input);

    String processPrediction(String personA, String personB, Map<String, Object> features);

    String getMostPopularPerson();
}
