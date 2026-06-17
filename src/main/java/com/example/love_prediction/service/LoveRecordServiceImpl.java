package com.example.love_prediction.service;

import com.example.love_prediction.converter.LoveRecordConverter;
import com.example.love_prediction.dao.LoveRecord;
import com.example.love_prediction.dao.LoveRecordRepository;
import com.example.love_prediction.dto.LoveRecordDTO;
import com.example.love_prediction.util.EncryptUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class LoveRecordServiceImpl implements LoveRecordService {

    private static final String[] MODEL_FEATURES = {
            "age_gap", "samerace", "attractive_o", "sinsere_o", "intelligence_o", "funny_o",
            "ambitous_o", "shared_interests_o", "attractive_important", "sincere_important",
            "intellicence_important", "funny_important", "ambtition_important",
            "shared_interests_important", "interests_correlate", "like", "guess_prob_liked",
            "weighted_rating"
    };

    private static final int[] LEFT = {
            1, 2, 3, 4, -1, 6, -1, -1, 9, 10, -1, -1, 13, -1, -1, 16, 17, 18, -1,
            -1, -1, 22, -1, 24, -1, -1, 27, 28, 29, 30, -1, -1, 33, -1, -1, 36,
            37, -1, -1, 40, -1, -1, 43, 44, 45, -1, -1, 48, -1, -1, 51, 52, -1,
            -1, 55, -1, -1
    };

    private static final int[] RIGHT = {
            26, 15, 8, 5, -1, 7, -1, -1, 12, 11, -1, -1, 14, -1, -1, 21, 20,
            19, -1, -1, -1, 23, -1, 25, -1, -1, 42, 35, 32, 31, -1, -1, 34,
            -1, -1, 39, 38, -1, -1, 41, -1, -1, 50, 47, 46, -1, -1, 49, -1,
            -1, 54, 53, -1, -1, 56, -1, -1
    };

    private static final int[] FEATURE = {
            15, 17, 15, 7, -2, 17, -2, -2, 7, 0, -2, -2, 16, -2, -2, 15, 10,
            0, -2, -2, -2, 16, -2, 10, -2, -2, 17, 2, 5, 16, -2, -2, 9, -2,
            -2, 14, 14, -2, -2, 10, -2, -2, 15, 5, 16, -2, -2, 10, -2, -2,
            2, 7, -2, -2, 16, -2, -2
    };

    private static final double[] THRESHOLD = {
            6.25, 6.896855, 4.75, 5.5, -2.0, 6.163308, -2.0, -2.0, 4.5, 2.5,
            -2.0, -2.0, 5.5, -2.0, -2.0, 5.25, 27.135, 2.5, -2.0, -2.0, -2.0,
            4.5, -2.0, 20.205, -2.0, -2.0, 6.630168, 5.5, 5.5, 4.5, -2.0,
            -2.0, 17.35, -2.0, -2.0, 0.155, -0.055, -2.0, -2.0, 19.72, -2.0,
            -2.0, 7.25, 7.5, 6.75, -2.0, -2.0, 18.275, -2.0, -2.0, 6.25,
            6.5, -2.0, -2.0, 5.75, -2.0, -2.0
    };

    private static final double[] PROBABILITY = {
            0.5, 0.26236, 0.149224, 0.037827, 0.0, 0.105499, 0.048267, 0.149949,
            0.192929, 0.08972, 0.020444, 0.135705, 0.251974, 0.19805, 0.356511,
            0.395059, 0.237179, 0.170833, 0.24357, 0.115599, 0.506195, 0.537558,
            0.398748, 0.572873, 0.520479, 0.676872, 0.671959, 0.406838, 0.295221,
            0.186305, 0.0, 0.229776, 0.437225, 0.571662, 0.284935, 0.550813,
            0.399083, 0.487418, 0.287452, 0.641799, 0.514496, 0.695324, 0.775263,
            0.679343, 0.570646, 0.49616, 0.68489, 0.751909, 0.606841, 0.795557,
            0.835296, 0.695995, 0.576593, 0.791, 0.873119, 0.799698, 0.893991
    };

    @Autowired
    private LoveRecordRepository loveRecordRepository;

    @Autowired
    private EncryptUtil encryptUtil;

    @Override
    public LoveRecordDTO getLoveRecordById(long id) {
        LoveRecord loveRecord = loveRecordRepository.findById(id).orElseThrow(RuntimeException::new);
        return LoveRecordConverter.convertLoveRecord(loveRecord);
    }

    @Override
    public Long addNewLoveRecord(LoveRecordDTO loveRecordDTO) {
        List<LoveRecord> loveRecordList = loveRecordRepository.findByPersonA(loveRecordDTO.getPersonA());
        for (LoveRecord loveRecord : loveRecordList) {
            if (loveRecord.getPersonA().equals(loveRecordDTO.getPersonA())
                    && loveRecord.getPersonB().equals(loveRecordDTO.getPersonB())) {
                throw new IllegalStateException(loveRecordDTO.getPersonA() + " 喜欢 "
                        + loveRecordDTO.getPersonB() + " 已经被记录");
            }
        }
        LoveRecord loveRecord = loveRecordRepository.save(LoveRecordConverter.convertLoveRecord(loveRecordDTO));
        return loveRecord.getId();
    }

    @Override
    public void deleteLoveRecordById(long id) {
        loveRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("id 为 " + id + " 的数据不存在"));
        loveRecordRepository.deleteById(id);
    }

    @Override
    @Transactional
    public LoveRecordDTO updateLoveRecordById(long id, String personA, String personB) {
        LoveRecord loveRecordInDB = loveRecordRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("id 为 " + id + " 的数据不存在"));
        if (StringUtils.hasLength(personA)) {
            loveRecordInDB.setPersonA(personA);
        }
        if (StringUtils.hasLength(personB)) {
            loveRecordInDB.setPersonB(personB);
        }
        return LoveRecordConverter.convertLoveRecord(loveRecordRepository.save(loveRecordInDB));
    }

    @Override
    @Transactional
    public void deleteLoveRecordByPersons(String personA, String personB) {
        loveRecordRepository.findByPersonAAndPersonB(personA, personB)
                .orElseThrow(() -> new IllegalArgumentException(personA + " 喜欢 " + personB + " 的数据不存在"));
        loveRecordRepository.deleteByPersonAAndPersonB(personA, personB);
    }

    @Override
    public String processNames(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "输入不能为空，请发送：你的名字 对方的名字";
        }
        String[] parts = input.trim().split("\\s+");
        if (parts.length != 2) {
            return "格式不对哦，请发送：你的名字 对方的名字，中间用空格隔开";
        }
        return processPrediction(parts[0].trim(), parts[1].trim(), null);
    }

    @Override
    public String processPrediction(String nameA, String nameB, Map<String, Object> features) {
        if (!StringUtils.hasLength(nameA) || !StringUtils.hasLength(nameB)) {
            return "两个名字都不能为空，请重新输入。";
        }

        String encryptedNameA = encryptUtil.encrypt(nameA.trim());
        String encryptedNameB = encryptUtil.encrypt(nameB.trim());
        Optional<LoveRecord> reverseRecord = loveRecordRepository.findByPersonAAndPersonB(encryptedNameB, encryptedNameA);
        Optional<LoveRecord> sameRecord = loveRecordRepository.findByPersonAAndPersonB(encryptedNameA, encryptedNameB);

        if (reverseRecord.isPresent()) {
            if (!sameRecord.isPresent()) {
                loveRecordRepository.save(new LoveRecord(encryptedNameA, encryptedNameB));
            }
            return "恭喜！对方也喜欢你，匹配成功。快去表白吧！";
        }

        if (!sameRecord.isPresent()) {
            loveRecordRepository.save(new LoveRecord(encryptedNameA, encryptedNameB));
        }

        Prediction prediction = predict(features);
        return String.format("根据 Speed Dating 数据集模型测算，你向 %s 表白的成功概率约为 %d%%。\n%s",
                nameB.trim(), prediction.percent, prediction.reason);
    }

    @Override
    public String getMostPopularPerson() {
        List<Object[]> result = loveRecordRepository.findMostPopularPerson();
        if (result == null || result.isEmpty()) {
            return "暂无数据，快去发起第一次查询吧。";
        }
        Object[] row = result.get(0);
        String person = encryptUtil.decrypt((String) row[0]);
        Long count = ((Number) row[1]).longValue();
        return String.format("当前最受欢迎的人：%s（被查询 %d 次）", person, count);
    }

    private Prediction predict(Map<String, Object> input) {
        double[] x = toModelFeatures(input);
        int node = 0;
        List<String> pathRules = new ArrayList<>();
        while (FEATURE[node] != -2) {
            int featureIndex = FEATURE[node];
            boolean goLeft = x[featureIndex] <= THRESHOLD[node];
            if (pathRules.size() < 3) {
                pathRules.add(describeRule(MODEL_FEATURES[featureIndex], x[featureIndex], THRESHOLD[node], goLeft));
            }
            node = goLeft ? LEFT[node] : RIGHT[node];
        }

        int percent = (int) Math.round(PROBABILITY[node] * 100);
        percent = Math.max(1, Math.min(99, percent));
        return new Prediction(percent, buildReason(percent, x, pathRules));
    }

    private double[] toModelFeatures(Map<String, Object> input) {
        double age = number(input, "age", 26.0);
        double targetAge = number(input, "targetAge", 26.0);
        double attractive = number(input, "attractive", 6.0);
        double sincere = number(input, "sincere", 7.0);
        double intelligence = number(input, "intelligence", 7.0);
        double funny = number(input, "funny", 7.0);
        double ambition = number(input, "ambition", 7.0);
        double sharedInterests = number(input, "sharedInterests", 6.0);
        double attractiveImportant = number(input, "attractiveImportant", 20.0);
        double sincereImportant = number(input, "sincereImportant", 18.18);
        double intelligenceImportant = number(input, "intelligenceImportant", 20.0);
        double funnyImportant = number(input, "funnyImportant", 18.0);
        double ambitionImportant = number(input, "ambitionImportant", 10.0);
        double sharedInterestsImportant = number(input, "sharedInterestsImportant", 10.64);
        double interestsCorrelate = number(input, "interestsCorrelate", 0.21);
        double like = number(input, "like", 6.0);
        double guessProbLiked = number(input, "guessProbLiked", 5.0);
        double sameRace = number(input, "sameRace", 0.0);

        double[] scores = {attractive, sincere, intelligence, funny, ambition, sharedInterests};
        double[] weights = {
                attractiveImportant, sincereImportant, intelligenceImportant,
                funnyImportant, ambitionImportant, sharedInterestsImportant
        };
        double weightedSum = 0.0;
        double weightSum = 0.0;
        for (int i = 0; i < scores.length; i++) {
            weightedSum += scores[i] * weights[i];
            weightSum += weights[i];
        }
        double weightedRating = weightedSum / Math.max(weightSum, 1.0);

        return new double[] {
                Math.abs(age - targetAge), clamp(sameRace, 0, 1), attractive, sincere, intelligence, funny,
                ambition, sharedInterests, attractiveImportant, sincereImportant, intelligenceImportant,
                funnyImportant, ambitionImportant, sharedInterestsImportant, interestsCorrelate, like,
                guessProbLiked, weightedRating
        };
    }

    private double number(Map<String, Object> input, String key, double defaultValue) {
        if (input == null || !input.containsKey(key) || input.get(key) == null) {
            return defaultValue;
        }
        Object value = input.get(key);
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (NumberFormatException ex) {
            return defaultValue;
        }
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private String describeRule(String feature, double value, double threshold, boolean goLeft) {
        String direction = goLeft ? "偏保守" : "偏积极";
        return String.format("模型查看「%s」：你的数值是 %.1f，历史样本里的分界线是 %.1f，所以进入%s分支",
                featureLabel(feature), value, threshold, direction);
    }

    private String buildReason(int percent, double[] features, List<String> pathRules) {
        String advice;
        if (percent >= 70) {
            advice = "模型认为信号很积极，可以认真推进。";
        } else if (percent >= 45) {
            advice = "模型认为有机会，但还需要更多互动来确认。";
        } else {
            advice = "模型认为当前把握偏低，建议先增加了解和共同话题。";
        }
        List<String> factors = buildFactorReasons(features);
        StringBuilder reason = new StringBuilder(advice);
        reason.append("\n\n先说明：这些输入不是分别投票后简单相加。模型会先把年龄、评分、偏好权重、共同兴趣和反馈信号整理成一组画像，再沿着历史数据学到的判断路线，一步步缩小到相似人群，最后取这类人群在 Speed Dating 数据集中的真实匹配比例作为概率。");
        if (!factors.isEmpty()) {
            reason.append("\n\n你的输入如何参与计算：\n").append(numberedLines(factors));
        }
        if (!pathRules.isEmpty()) {
            reason.append("\n\n这一次模型实际走过的判断路线：\n").append(numberedLines(pathRules));
            reason.append("\n\n怎样理解这条路线：上面出现的几个指标，是模型在当前这组输入下认为最能继续区分结果的几个问题；没有出现在路线里的指标并不是没用，它们已经参与了综合评分、画像描述，或者会在其他输入组合的分支中发挥作用。");
            reason.append("\n\n分界线说明：6.3、6.9、4.8 这类数字不是人工规定的及格线，而是模型从历史速配样本中自动学到的分界点。比如分界线 6.3 的意思是，历史数据里在这个数值两侧的人群，后续匹配结果出现了比较明显的差异。");
        }
        return reason.toString();
    }

    private String numberedLines(List<String> items) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                builder.append("\n");
            }
            builder.append(i + 1).append(". ").append(items.get(i));
        }
        return builder.toString();
    }

    private List<String> buildFactorReasons(double[] x) {
        List<String> factors = new ArrayList<>();
        double ageGap = x[0];
        double sameRace = x[1];
        double attractive = x[2];
        double sincere = x[3];
        double intelligence = x[4];
        double funny = x[5];
        double ambition = x[6];
        double sharedInterests = x[7];
        double attractiveImportant = x[8];
        double sincereImportant = x[9];
        double intelligenceImportant = x[10];
        double funnyImportant = x[11];
        double ambitionImportant = x[12];
        double sharedInterestsImportant = x[13];
        double interestsCorrelate = x[14];
        double like = x[15];
        double guessProbLiked = x[16];
        double weightedRating = x[17];

        factors.add(String.format("综合评分 %.1f：它不是单独填写的一项，而是把吸引力 %.1f、真诚度 %.1f、聪明程度 %.1f、幽默感 %.1f、上进心 %.1f、共同兴趣 %.1f 按你设置的重视程度加权算出来的，所以六个评分和六个权重都已经参与计算",
                weightedRating, attractive, sincere, intelligence, funny, ambition, sharedInterests));
        factors.add(String.format("综合评价：%s", 
                level(weightedRating, 7.0, 5.5, "整体吸引力较强", "整体评价中等", "整体评价偏保守")));
        factors.add(String.format("共同兴趣评分为 %.1f，%s", sharedInterests,
                level(sharedInterests, 7.0, 5.0, "互动话题基础较好", "仍有一定共同话题", "共同话题基础偏弱")));
        factors.add(String.format("兴趣相似性为 %.2f，%s", interestsCorrelate,
                level(interestsCorrelate, 0.30, 0.00, "兴趣结构比较接近", "兴趣相似度一般", "兴趣差异较明显")));
        factors.add(String.format("你判断对方喜欢你的可能性为 %.1f，%s", guessProbLiked,
                level(guessProbLiked, 7.0, 5.0, "对方反馈信号较积极", "对方反馈信号还不确定", "对方反馈信号偏弱")));

        if (ageGap <= 3.0) {
            factors.add(String.format("年龄差 %.0f 岁，年龄匹配度较高", ageGap));
        } else if (ageGap >= 8.0) {
            factors.add(String.format("年龄差 %.0f 岁，可能带来生活阶段差异", ageGap));
        }

        if (sameRace >= 0.5) {
            factors.add("文化背景相近，沟通成本可能更低");
        }
        if (like >= 7.0) {
            factors.add(String.format("你对对方的整体喜欢程度为 %.1f，主观意愿较强", like));
        }
        if (attractive >= 7.0 && funny >= 7.0) {
            factors.add("吸引力和幽默感评分都较高，初始好感基础较好");
        }
        factors.add(String.format("你的偏好权重也会改变综合评分：吸引力 %.0f、真诚 %.0f、聪明 %.0f、幽默 %.0f、上进心 %.0f、共同兴趣 %.0f；权重越高，对综合评分影响越大",
                attractiveImportant, sincereImportant, intelligenceImportant, funnyImportant,
                ambitionImportant, sharedInterestsImportant));
        return factors;
    }

    private String featureLabel(String feature) {
        if ("age_gap".equals(feature)) {
            return "年龄差";
        }
        if ("samerace".equals(feature)) {
            return "文化背景是否相近";
        }
        if ("attractive_o".equals(feature)) {
            return "吸引力评分";
        }
        if ("sinsere_o".equals(feature)) {
            return "真诚度评分";
        }
        if ("intelligence_o".equals(feature)) {
            return "聪明程度评分";
        }
        if ("funny_o".equals(feature)) {
            return "幽默感评分";
        }
        if ("ambitous_o".equals(feature)) {
            return "上进心评分";
        }
        if ("shared_interests_o".equals(feature)) {
            return "共同兴趣评分";
        }
        if ("attractive_important".equals(feature)) {
            return "你对吸引力的重视程度";
        }
        if ("sincere_important".equals(feature)) {
            return "你对真诚的重视程度";
        }
        if ("intellicence_important".equals(feature)) {
            return "你对聪明程度的重视程度";
        }
        if ("funny_important".equals(feature)) {
            return "你对幽默感的重视程度";
        }
        if ("ambtition_important".equals(feature)) {
            return "你对上进心的重视程度";
        }
        if ("shared_interests_important".equals(feature)) {
            return "你对共同兴趣的重视程度";
        }
        if ("interests_correlate".equals(feature)) {
            return "兴趣相似性";
        }
        if ("like".equals(feature)) {
            return "你对对方的喜欢程度";
        }
        if ("guess_prob_liked".equals(feature)) {
            return "你判断对方喜欢你的可能性";
        }
        if ("weighted_rating".equals(feature)) {
            return "偏好加权后的综合评分";
        }
        return feature;
    }

    private String level(double value, double high, double middle, String highText, String middleText, String lowText) {
        if (value >= high) {
            return highText;
        }
        if (value >= middle) {
            return middleText;
        }
        return lowText;
    }

    private static class Prediction {
        private final int percent;
        private final String reason;

        private Prediction(int percent, String reason) {
            this.percent = percent;
            this.reason = reason;
        }
    }
}
