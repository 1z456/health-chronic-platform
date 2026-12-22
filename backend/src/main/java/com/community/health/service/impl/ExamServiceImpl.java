package com.community.health.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.community.health.common.BusinessException;
import com.community.health.dto.ExamQuery;
import com.community.health.entity.PhysicalExam;
import com.community.health.entity.Resident;
import com.community.health.mapper.PhysicalExamMapper;
import com.community.health.mapper.ResidentMapper;
import com.community.health.service.AlertService;
import com.community.health.service.ExamService;
import com.community.health.util.IndicatorEvaluator;
import com.community.health.vo.ImportResultVO;
import com.community.health.vo.TrendPointVO;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 体检数据服务：录入、批量导入、趋势、异常预警联动
 */
@Service
public class ExamServiceImpl extends ServiceImpl<PhysicalExamMapper, PhysicalExam> implements ExamService {

    private static final String[] HEADERS = {"居民档案编号", "体检日期", "体检类型", "身高(cm)", "体重(kg)",
            "收缩压(mmHg)", "舒张压(mmHg)", "空腹血糖(mmol/L)", "糖化血红蛋白(%)",
            "总胆固醇(mmol/L)", "甘油三酯(mmol/L)", "高密度脂蛋白(mmol/L)", "低密度脂蛋白(mmol/L)",
            "结论", "体检医生"};

    private static final DataFormatter FORMATTER = new DataFormatter();

    private final ResidentMapper residentMapper;
    private final AlertService alertService;
    private final IndicatorEvaluator evaluator;

    public ExamServiceImpl(ResidentMapper residentMapper, AlertService alertService, IndicatorEvaluator evaluator) {
        this.residentMapper = residentMapper;
        this.alertService = alertService;
        this.evaluator = evaluator;
    }

    @Override
    public IPage<PhysicalExam> pageQuery(ExamQuery query) {
        LambdaQueryWrapper<PhysicalExam> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(query.getResidentId())) {
            wrapper.eq(PhysicalExam::getResidentId, query.getResidentId());
        }
        if (query.getStartDate() != null) {
            wrapper.ge(PhysicalExam::getExamDate, query.getStartDate());
        }
        if (query.getEndDate() != null) {
            wrapper.le(PhysicalExam::getExamDate, query.getEndDate());
        }
        if (query.getAbnormalFlag() != null) {
            wrapper.eq(PhysicalExam::getAbnormalFlag, query.getAbnormalFlag());
        }
        if (StringUtils.hasText(query.getKeyword())) {
            String kw = query.getKeyword().trim();
            List<String> ids = residentIds(kw);
            if (ids.isEmpty()) {
                return new Page<>(query.getCurrent(), query.getSize(), 0);
            }
            wrapper.in(PhysicalExam::getResidentId, ids);
        }
        wrapper.orderByDesc(PhysicalExam::getExamDate).orderByDesc(PhysicalExam::getCreateTime);
        Page<PhysicalExam> page = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        fillResident(page.getRecords());
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createExam(PhysicalExam exam) {
        exam.setId(null);
        if (residentMapper.selectById(exam.getResidentId()) == null) {
            throw new BusinessException("居民档案不存在");
        }
        if (exam.getExamDate() != null && exam.getExamDate().isAfter(LocalDate.now())) {
            throw new BusinessException("体检日期不能晚于今天");
        }
        applyCalculatedFields(exam);
        save(exam);
        alertService.createAlerts(exam.getResidentId(), "体检", exam.getId(),
                evaluator.evaluate(exam));
        return exam.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateExam(PhysicalExam exam) {
        PhysicalExam origin = exam.getId() == null ? null : getById(exam.getId());
        if (origin == null) {
            throw new BusinessException("体检记录不存在");
        }
        if (exam.getExamDate() != null && exam.getExamDate().isAfter(LocalDate.now())) {
            throw new BusinessException("体检日期不能晚于今天");
        }
        // 体检记录不允许改挂到其他居民，避免预警与档案错位
        exam.setResidentId(origin.getResidentId());
        applyCalculatedFields(exam);
        updateById(exam);
        alertService.removeBySource("体检", exam.getId());
        alertService.createAlerts(exam.getResidentId(), "体检", exam.getId(), evaluator.evaluate(exam));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExam(String id) {
        removeById(id);
        alertService.removeBySource("体检", id);
    }

    @Override
    public List<TrendPointVO> trend(String residentId) {
        List<PhysicalExam> exams = list(new LambdaQueryWrapper<PhysicalExam>()
                .eq(PhysicalExam::getResidentId, residentId)
                .orderByAsc(PhysicalExam::getExamDate));
        List<TrendPointVO> result = new ArrayList<>();
        for (PhysicalExam exam : exams) {
            TrendPointVO point = new TrendPointVO();
            point.setExamDate(exam.getExamDate());
            point.setSbp(exam.getSbp());
            point.setDbp(exam.getDbp());
            point.setFbg(exam.getFbg());
            point.setHba1c(exam.getHba1c());
            point.setTc(exam.getTc());
            point.setTg(exam.getTg());
            point.setBmi(exam.getBmi());
            point.setWeight(exam.getWeight());
            point.setAbnormalFlag(exam.getAbnormalFlag());
            result.add(point);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ImportResultVO importExcel(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要导入的文件");
        }
        ImportResultVO result = new ImportResultVO();
        try (Workbook workbook = WorkbookFactory.create(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null || sheet.getLastRowNum() < 1) {
                throw new BusinessException("导入文件为空，请使用标准模板");
            }
            Map<String, Integer> headerIndex = readHeader(sheet.getRow(0));
            for (String required : new String[]{"居民档案编号", "体检日期"}) {
                if (!headerIndex.containsKey(required)) {
                    throw new BusinessException("模板缺少必需列：" + required);
                }
            }
            Map<String, Resident> residentCache = new HashMap<>();
            for (int r = 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null || isBlankRow(row)) {
                    continue;
                }
                result.setTotal(result.getTotal() + 1);
                try {
                    PhysicalExam exam = parseRow(row, headerIndex, residentCache);
                    applyCalculatedFields(exam);
                    save(exam);
                    alertService.createAlerts(exam.getResidentId(), "体检", exam.getId(), evaluator.evaluate(exam));
                    result.setSuccess(result.getSuccess() + 1);
                } catch (Exception e) {
                    result.setFailed(result.getFailed() + 1);
                    if (result.getErrors().size() < 20) {
                        result.getErrors().add("第 " + (r + 1) + " 行：" + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            throw new BusinessException("文件解析失败，请确认文件格式为 Excel");
        }
        return result;
    }

    @Override
    public byte[] buildTemplate() {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("体检数据导入模板");
            Row header = sheet.createRow(0);
            for (int i = 0; i < HEADERS.length; i++) {
                header.createCell(i).setCellValue(HEADERS[i]);
                sheet.setColumnWidth(i, 18 * 256);
            }
            Row example = sheet.createRow(1);
            String[] demo = {"JK2026120001", LocalDate.now().toString(), "体检", "170", "65",
                    "138", "86", "5.6", "5.6", "4.8", "1.2", "1.3", "2.8", "血压偏高，建议复查", "王医生"};
            for (int i = 0; i < demo.length; i++) {
                example.createCell(i).setCellValue(demo[i]);
            }
            Sheet tips = workbook.createSheet("填写说明");
            String[] notes = {
                    "1. 居民档案编号必须为系统中已存在的档案编号；",
                    "2. 体检日期格式为 yyyy-MM-dd，例如 2026-12-01；",
                    "3. 身高单位为厘米，体重单位为千克，系统自动计算 BMI；",
                    "4. 血压单位 mmHg，血糖与血脂单位 mmol/L；",
                    "5. 空白指标视为未检测，不影响导入；",
                    "6. 导入时系统自动判定异常指标并生成健康预警。"
            };
            for (int i = 0; i < notes.length; i++) {
                tips.createRow(i).createCell(0).setCellValue(notes[i]);
            }
            tips.setColumnWidth(0, 80 * 256);
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException("模板生成失败");
        }
    }

    private void applyCalculatedFields(PhysicalExam exam) {
        exam.setBmi(evaluator.calcBmi(exam.getHeight(), exam.getWeight()));
        List<IndicatorEvaluator.Abnormal> abnormals = evaluator.evaluate(exam);
        exam.setAbnormalFlag(abnormals.isEmpty() ? 0 : 1);
        exam.setAbnormalItems(abnormals.stream().map(IndicatorEvaluator.Abnormal::indicator)
                .distinct().collect(Collectors.joining(",")));
        if (!StringUtils.hasText(exam.getConclusion())) {
            exam.setConclusion(abnormals.isEmpty() ? "各项指标未见明显异常" : "存在 " + abnormals.size() + " 项异常指标，建议复查");
        }
    }

    private List<String> residentIds(String keyword) {
        return residentMapper.selectList(new LambdaQueryWrapper<Resident>()
                        .select(Resident::getId)
                        .and(w -> w.like(Resident::getName, keyword).or().like(Resident::getArchiveNo, keyword)))
                .stream().map(Resident::getId).toList();
    }

    private void fillResident(List<PhysicalExam> records) {
        if (records.isEmpty()) {
            return;
        }
        List<String> ids = records.stream().map(PhysicalExam::getResidentId).distinct().toList();
        Map<String, Resident> map = residentMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(Resident::getId, Function.identity()));
        for (PhysicalExam record : records) {
            Resident resident = map.get(record.getResidentId());
            if (resident != null) {
                record.setResidentName(resident.getName());
                record.setArchiveNo(resident.getArchiveNo());
            }
        }
    }

    private Map<String, Integer> readHeader(Row row) {
        if (row == null) {
            throw new BusinessException("模板表头为空");
        }
        Map<String, Integer> map = new LinkedHashMap<>();
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null) {
                String name = FORMATTER.formatCellValue(cell).trim();
                if (!name.isEmpty()) {
                    map.put(name, i);
                }
            }
        }
        return map;
    }

    private boolean isBlankRow(Row row) {
        for (int i = 0; i < row.getLastCellNum(); i++) {
            Cell cell = row.getCell(i);
            if (cell != null && StringUtils.hasText(cell.toString())) {
                return false;
            }
        }
        return true;
    }

    private PhysicalExam parseRow(Row row, Map<String, Integer> header, Map<String, Resident> cache) {
        String archiveNo = text(row, header.get("居民档案编号"));
        if (!StringUtils.hasText(archiveNo)) {
            throw new BusinessException("居民档案编号不能为空");
        }
        Resident resident = cache.computeIfAbsent(archiveNo, key -> residentMapper.selectOne(
                new LambdaQueryWrapper<Resident>().eq(Resident::getArchiveNo, key), false));
        if (resident == null) {
            throw new BusinessException("档案编号 " + archiveNo + " 在系统中不存在");
        }
        PhysicalExam exam = new PhysicalExam();
        exam.setResidentId(resident.getId());
        exam.setExamDate(date(row, header.get("体检日期")));
        exam.setExamType(defaultText(row, header.get("体检类型"), "体检"));
        exam.setHeight(decimal(row, header.get("身高(cm)")));
        exam.setWeight(decimal(row, header.get("体重(kg)")));
        exam.setSbp(integer(row, header.get("收缩压(mmHg)")));
        exam.setDbp(integer(row, header.get("舒张压(mmHg)")));
        exam.setFbg(decimal(row, header.get("空腹血糖(mmol/L)")));
        exam.setHba1c(decimal(row, header.get("糖化血红蛋白(%)")));
        exam.setTc(decimal(row, header.get("总胆固醇(mmol/L)")));
        exam.setTg(decimal(row, header.get("甘油三酯(mmol/L)")));
        exam.setHdl(decimal(row, header.get("高密度脂蛋白(mmol/L)")));
        exam.setLdl(decimal(row, header.get("低密度脂蛋白(mmol/L)")));
        exam.setConclusion(text(row, header.get("结论")));
        exam.setExaminer(text(row, header.get("体检医生")));
        return exam;
    }

    private String text(Row row, Integer index) {
        if (index == null) {
            return null;
        }
        Cell cell = row.getCell(index);
        return cell == null ? null : FORMATTER.formatCellValue(cell);
    }

    private String defaultText(Row row, Integer index, String defaultValue) {
        String value = text(row, index);
        return StringUtils.hasText(value) ? value : defaultValue;
    }

    private BigDecimal decimal(Row row, Integer index) {
        String value = text(row, index);
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return new BigDecimal(value.trim().replace(",", ""));
        } catch (NumberFormatException e) {
            throw new BusinessException("指标数值格式错误：" + value);
        }
    }

    private Integer integer(Row row, Integer index) {
        BigDecimal value = decimal(row, index);
        return value == null ? null : value.intValue();
    }

    private LocalDate date(Row row, Integer index) {
        if (index == null) {
            throw new BusinessException("体检日期不能为空");
        }
        Cell cell = row.getCell(index);
        if (cell == null) {
            throw new BusinessException("体检日期不能为空");
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            return cell.getLocalDateTimeCellValue().toLocalDate();
        }
        String value = text(row, index);
        if (!StringUtils.hasText(value)) {
            throw new BusinessException("体检日期不能为空");
        }
        for (String pattern : new String[]{"yyyy-MM-dd", "yyyy/MM/dd", "yyyy.MM.dd"}) {
            try {
                return LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern(pattern));
            } catch (Exception ignored) {
                // try next pattern
            }
        }
        throw new BusinessException("体检日期格式错误：" + value + "，应为 yyyy-MM-dd");
    }
}
