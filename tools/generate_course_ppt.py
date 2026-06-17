import html
import os
import zipfile


OUT = os.path.abspath("love-prediction-course-report.pptx")

SLIDES = [
    {
        "title": "恋爱预测网站课程汇报",
        "subtitle": "基于 Speed Dating 数据特征的表白成功概率预测系统",
        "bullets": [
            "项目名称：Love Prediction",
            "技术栈：Spring Boot + MySQL + Docker + 微信云托管",
            "线上访问：love-consult.site",
        ],
        "accent": "E94F7A",
    },
    {
        "title": "项目背景与目标",
        "bullets": [
            "传统“恋爱测试”通常依赖随机数或固定话术，缺少可解释的数据依据。",
            "本项目尝试参考 Speed Dating 数据集中的评分、偏好和兴趣相关变量，构建一个可交互的预测网站。",
            "用户输入自身与目标对象信息后，系统输出表白成功概率，并给出简短解释。",
            "项目同时支持本地测试与云端部署，已绑定自定义域名便于演示。",
        ],
        "accent": "36A2EB",
    },
    {
        "title": "需求与功能完成情况",
        "table": [
            ["功能要求", "当前实现"],
            ["输入双方基本信息", "已实现：姓名、年龄、同文化背景等"],
            ["输入评分与偏好", "已实现：吸引力、真诚、聪明、幽默、上进心、共同兴趣及权重"],
            ["提取关键特征", "已实现特征转换：年龄差、兴趣相似性、加权综合评分等"],
            ["替换随机输出", "已实现：使用内置决策树模型输出稳定概率"],
            ["数据库与云部署", "已实现：MySQL 存储、微信云托管、HTTPS 域名访问"],
        ],
        "accent": "2BB673",
    },
    {
        "title": "系统总体架构",
        "diagram": [
            ("用户浏览器", "填写信息 / 查看预测"),
            ("Spring Boot 后端", "REST API / 业务逻辑"),
            ("预测模块", "特征转换 / 决策树推理"),
            ("MySQL 数据库", "查询记录 / 互选匹配"),
            ("微信云托管", "容器部署 / 自定义域名"),
        ],
        "bullets": [
            "前端页面由 Spring Boot 静态资源托管，接口通过 fetch 请求后端。",
            "后端负责姓名加密、数据库记录、互选判断和模型预测。",
            "云端默认使用内网数据库地址，本地开发使用 local profile 外网地址。",
        ],
        "accent": "8064A2",
    },
    {
        "title": "用户输入与前端交互",
        "bullets": [
            "基础信息：用户姓名、目标对象姓名、双方年龄、是否同文化背景。",
            "用户评分：吸引力、真诚度、聪明程度、幽默感、上进心、共同兴趣、整体喜欢程度。",
            "偏好权重：用户对各项品质的重视程度，用于计算加权综合评分。",
            "交互方式：提交表单后调用 /api/love，热门查询对象通过 /api/popular 展示。",
        ],
        "accent": "F5A623",
    },
    {
        "title": "数据集与特征设计",
        "bullets": [
            "参考数据集：Speed Dating 实验数据，包含双方评分、偏好、兴趣相似性与最终匹配结果。",
            "核心特征：age_gap、samerace、attractive_o、sincere_o、funny_o、shared_interests_o。",
            "偏好特征：attractive_important、sincere_important、funny_important、shared_interests_important。",
            "派生特征：weighted_rating = 各项评分按偏好权重加权后的综合评分。",
            "说明：当前项目内置模型参数，未在运行时读取 CSV 重新训练。",
        ],
        "accent": "4A90E2",
    },
    {
        "title": "预测逻辑：两层判断",
        "bullets": [
            "第一层：互选匹配判断。若数据库中已存在 B -> A 的记录，当 A 查询 B 时直接提示匹配成功。",
            "第二层：模型概率预测。若没有互选记录，则将用户输入转换为 18 个模型特征。",
            "模型使用决策树数组进行推理：FEATURE、THRESHOLD、LEFT、RIGHT、PROBABILITY。",
            "最终概率会限制在 1% 到 99% 之间，避免输出绝对化结论。",
        ],
        "accent": "E94F7A",
    },
    {
        "title": "决策树模型如何工作",
        "bullets": [
            "从根节点开始，每个节点选择一个特征，并判断该特征是否小于等于阈值。",
            "例如第一层主要判断整体喜欢程度 like 是否高于约 6.25。",
            "后续节点会继续参考 guess_prob_liked、shared_interests_o、weighted_rating、interests_correlate 等特征。",
            "走到叶子节点后，从 PROBABILITY 数组取出对应概率，转换为百分比输出。",
        ],
        "code": [
            "while (FEATURE[node] != -2) {",
            "  featureIndex = FEATURE[node];",
            "  goLeft = x[featureIndex] <= THRESHOLD[node];",
            "  node = goLeft ? LEFT[node] : RIGHT[node];",
            "}",
            "percent = round(PROBABILITY[node] * 100);",
        ],
        "accent": "7ED321",
    },
    {
        "title": "数据库设计与隐私处理",
        "bullets": [
            "核心表：love_record，用于保存 person_a、person_b 与 created_at。",
            "姓名在入库前经过 AES 加密，避免直接存储明文姓名。",
            "数据库不仅用于记录查询，还支持“互相喜欢”判断与热门查询对象统计。",
            "JPA Repository 提供按双方姓名查询、删除和热门对象聚合查询。",
        ],
        "accent": "50E3C2",
    },
    {
        "title": "部署与外网访问",
        "bullets": [
            "项目通过 Dockerfile 构建镜像：Maven 编译 jar，JRE 镜像运行 jar。",
            "默认 cloud profile 通过环境变量连接云端 MySQL 数据库。",
            "local profile 使用外网数据库地址，方便本地开发与测试。",
            "微信云托管已绑定自定义域名 love-consult.site，HTTPS 已开启。",
            "用户现在可直接通过简洁域名访问系统。",
        ],
        "accent": "9013FE",
    },
    {
        "title": "测试与演示流程",
        "bullets": [
            "本地测试：mvnw spring-boot:run -Dspring-boot.run.profiles=local。",
            "云端测试：访问 https://love-consult.site，填写表单并提交。",
            "接口测试：GET /api/popular 查看热门查询对象；POST /api/love 获取预测结果。",
            "数据库验证：提交后 love_record 表新增加密后的查询记录。",
            "演示亮点：再次用反向姓名查询，可触发互选匹配成功提示。",
        ],
        "accent": "D0021B",
    },
    {
        "title": "总结与改进方向",
        "bullets": [
            "项目完成了从用户输入、特征转换、模型预测、数据库记录到云端访问的完整链路。",
            "当前预测模型已替代随机数输出，能够根据用户评分和偏好给出稳定结果。",
            "后续可补充训练脚本：读取 speeddating.csv，完成数据清洗、训练、评估和模型导出。",
            "可进一步优化：修复中文乱码、隐藏数据库密码、增加模型评估指标、完善前端视觉和移动端体验。",
        ],
        "accent": "417505",
    },
]


def esc(s):
    return html.escape(str(s), quote=True)


def shape_text(x, y, w, h, text, size=24, color="333333", bold=False, fill=None, border=None, align="l"):
    fill_xml = ""
    if fill:
        fill_xml = f"<a:solidFill><a:srgbClr val=\"{fill}\"/></a:solidFill>"
    else:
        fill_xml = "<a:noFill/>"
    border_xml = ""
    if border:
        border_xml = f"<a:ln w=\"12700\"><a:solidFill><a:srgbClr val=\"{border}\"/></a:solidFill></a:ln>"
    else:
        border_xml = "<a:ln><a:noFill/></a:ln>"
    bold_attr = " b=\"1\"" if bold else ""
    return f"""
<p:sp>
  <p:nvSpPr><p:cNvPr id=\"{shape_text.next_id}\" name=\"TextBox {shape_text.next_id}\"/><p:cNvSpPr txBox=\"1\"/><p:nvPr/></p:nvSpPr>
  <p:spPr><a:xfrm><a:off x=\"{x}\" y=\"{y}\"/><a:ext cx=\"{w}\" cy=\"{h}\"/></a:xfrm><a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom>{fill_xml}{border_xml}</p:spPr>
  <p:txBody><a:bodyPr wrap=\"square\" lIns=\"152400\" tIns=\"91440\" rIns=\"152400\" bIns=\"91440\"/><a:lstStyle/>
    <a:p><a:pPr algn=\"{align}\"/><a:r><a:rPr lang=\"zh-CN\" sz=\"{size * 100}\"{bold_attr}><a:solidFill><a:srgbClr val=\"{color}\"/></a:solidFill><a:latin typeface=\"Microsoft YaHei\"/><a:ea typeface=\"Microsoft YaHei\"/></a:rPr><a:t>{esc(text)}</a:t></a:r></a:p>
  </p:txBody>
</p:sp>"""


shape_text.next_id = 2


def bullet_box(x, y, w, h, bullets, accent):
    paras = []
    for bullet in bullets:
        paras.append(f"""
<a:p>
  <a:pPr marL=\"342900\" indent=\"-228600\"><a:buChar char=\"•\"/></a:pPr>
  <a:r><a:rPr lang=\"zh-CN\" sz=\"2200\"><a:solidFill><a:srgbClr val=\"333333\"/></a:solidFill><a:latin typeface=\"Microsoft YaHei\"/><a:ea typeface=\"Microsoft YaHei\"/></a:rPr><a:t>{esc(bullet)}</a:t></a:r>
</a:p>""")
    shape_text.next_id += 1
    return f"""
<p:sp>
  <p:nvSpPr><p:cNvPr id=\"{shape_text.next_id}\" name=\"Bullets {shape_text.next_id}\"/><p:cNvSpPr txBox=\"1\"/><p:nvPr/></p:nvSpPr>
  <p:spPr><a:xfrm><a:off x=\"{x}\" y=\"{y}\"/><a:ext cx=\"{w}\" cy=\"{h}\"/></a:xfrm><a:prstGeom prst=\"roundRect\"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val=\"FFFFFF\"/></a:solidFill><a:ln w=\"12700\"><a:solidFill><a:srgbClr val=\"{accent}\"/></a:solidFill></a:ln></p:spPr>
  <p:txBody><a:bodyPr wrap=\"square\" lIns=\"228600\" tIns=\"182880\" rIns=\"228600\" bIns=\"182880\"/><a:lstStyle/>
    {''.join(paras)}
  </p:txBody>
</p:sp>"""


def table_shape(rows, accent):
    x, y, w, h = 914400, 1600200, 10972800, 4200000
    row_h = h // len(rows)
    col_w = [3429000, w - 3429000]
    xml = []
    for r, row in enumerate(rows):
        cx = x
        for c, val in enumerate(row):
            fill = accent if r == 0 else ("F7F9FC" if r % 2 else "FFFFFF")
            color = "FFFFFF" if r == 0 else "333333"
            bold = r == 0
            xml.append(shape_text(cx, y + r * row_h, col_w[c], row_h, val, 18 if r else 20, color, bold, fill, "D9E2EC"))
            shape_text.next_id += 1
            cx += col_w[c]
    return "".join(xml)


def diagram_shape(items, accent):
    x0, y0 = 762000, 1530000
    box_w, box_h, gap = 2286000, 900000, 254000
    xml = []
    for i, (title, desc) in enumerate(items):
        x = x0 + (i % 3) * (box_w + 762000)
        y = y0 + (i // 3) * (box_h + 762000)
        xml.append(shape_text(x, y, box_w, box_h, f"{title}\n{desc}", 18, "333333", True, "FFFFFF", accent, "ctr"))
        shape_text.next_id += 1
        if i < len(items) - 1 and i != 2:
            xml.append(shape_text(x + box_w + 101600, y + 250000, 400000, 350000, "→", 28, accent, True, None, None, "ctr"))
            shape_text.next_id += 1
    return "".join(xml)


def code_shape(lines):
    text = "\n".join(lines)
    shape_text.next_id += 1
    return shape_text(1524000, 4300000, 9753600, 1750000, text, 16, "E8F1FF", False, "1F2937", "1F2937")


def slide_xml(slide, idx):
    shape_text.next_id = 2
    accent = slide.get("accent", "E94F7A")
    parts = [
        f"""
<p:sp>
  <p:nvSpPr><p:cNvPr id=\"1\" name=\"Background\"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
  <p:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"12192000\" cy=\"6858000\"/></a:xfrm><a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val=\"F4F7FB\"/></a:solidFill><a:ln><a:noFill/></a:ln></p:spPr>
</p:sp>""",
        f"""
<p:sp>
  <p:nvSpPr><p:cNvPr id=\"2\" name=\"Accent\"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
  <p:spPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"12192000\" cy=\"330200\"/></a:xfrm><a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val=\"{accent}\"/></a:solidFill><a:ln><a:noFill/></a:ln></p:spPr>
</p:sp>""",
    ]
    shape_text.next_id = 3
    parts.append(shape_text(762000, 520000, 10668000, 650000, slide["title"], 32, "1F2937", True))
    shape_text.next_id += 1

    if "subtitle" in slide:
        parts.append(shape_text(762000, 1250000, 10668000, 520000, slide["subtitle"], 22, accent, True))
        shape_text.next_id += 1
        parts.append(bullet_box(762000, 2050000, 10668000, 3100000, slide.get("bullets", []), accent))
    elif "table" in slide:
        parts.append(table_shape(slide["table"], accent))
    elif "diagram" in slide:
        parts.append(diagram_shape(slide["diagram"], accent))
        parts.append(bullet_box(762000, 4650000, 10668000, 1450000, slide.get("bullets", []), accent))
    else:
        height = 3000000 if "code" in slide else 4450000
        parts.append(bullet_box(914400, 1500000, 10363200, height, slide.get("bullets", []), accent))
        if "code" in slide:
            parts.append(code_shape(slide["code"]))

    parts.append(shape_text(10350000, 6300000, 1200000, 250000, f"{idx}/{len(SLIDES)}", 10, "7B8794", False, None, None, "r"))

    return f"""<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>
<p:sld xmlns:a=\"http://schemas.openxmlformats.org/drawingml/2006/main\" xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\" xmlns:p=\"http://schemas.openxmlformats.org/presentationml/2006/main\">
  <p:cSld><p:spTree>
    <p:nvGrpSpPr><p:cNvPr id=\"1\" name=\"\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>
    <p:grpSpPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"0\" cy=\"0\"/><a:chOff x=\"0\" y=\"0\"/><a:chExt cx=\"0\" cy=\"0\"/></a:xfrm></p:grpSpPr>
    {''.join(parts)}
  </p:spTree></p:cSld>
  <p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr>
</p:sld>"""


CONTENT_TYPES = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/ppt/presentation.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml"/>
  <Override PartName="/ppt/slideMasters/slideMaster1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml"/>
  <Override PartName="/ppt/slideLayouts/slideLayout1.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml"/>
  <Override PartName="/ppt/theme/theme1.xml" ContentType="application/vnd.openxmlformats-officedocument.theme+xml"/>
""" + "\n".join(
    f'  <Override PartName="/ppt/slides/slide{i}.xml" ContentType="application/vnd.openxmlformats-officedocument.presentationml.slide+xml"/>'
    for i in range(1, len(SLIDES) + 1)
) + "\n</Types>"


ROOT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="ppt/presentation.xml"/>
</Relationships>"""


def presentation_xml():
    sld_ids = "\n".join(
        f'<p:sldId id="{255 + i}" r:id="rId{i}"/>' for i in range(1, len(SLIDES) + 1)
    )
    return f"""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:presentation xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:sldMasterIdLst><p:sldMasterId id="2147483648" r:id="rId{len(SLIDES) + 1}"/></p:sldMasterIdLst>
  <p:sldIdLst>{sld_ids}</p:sldIdLst>
  <p:sldSz cx="12192000" cy="6858000" type="wide"/>
  <p:notesSz cx="6858000" cy="9144000"/>
</p:presentation>"""


def presentation_rels():
    rels = [
        f'<Relationship Id="rId{i}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide{i}.xml"/>'
        for i in range(1, len(SLIDES) + 1)
    ]
    rels.append(f'<Relationship Id="rId{len(SLIDES) + 1}" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="slideMasters/slideMaster1.xml"/>')
    return '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>\n<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">\n  ' + "\n  ".join(rels) + "\n</Relationships>"


SLIDE_LAYOUT = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main" type="blank" preserve="1">
  <p:cSld name="Blank"><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld>
  <p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr>
</p:sldLayout>"""


SLIDE_LAYOUT_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideMaster" Target="../slideMasters/slideMaster1.xml"/>
</Relationships>"""


SLIDE_MASTER = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<p:sldMaster xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships" xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
  <p:cSld><p:spTree><p:nvGrpSpPr><p:cNvPr id="1" name=""/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x="0" y="0"/><a:ext cx="0" cy="0"/><a:chOff x="0" y="0"/><a:chExt cx="0" cy="0"/></a:xfrm></p:grpSpPr></p:spTree></p:cSld>
  <p:clrMap bg1="lt1" tx1="dk1" bg2="lt2" tx2="dk2" accent1="accent1" accent2="accent2" accent3="accent3" accent4="accent4" accent5="accent5" accent6="accent6" hlink="hlink" folHlink="folHlink"/>
  <p:sldLayoutIdLst><p:sldLayoutId id="2147483649" r:id="rId1"/></p:sldLayoutIdLst>
  <p:txStyles><p:titleStyle/><p:bodyStyle/><p:otherStyle/></p:txStyles>
</p:sldMaster>"""


SLIDE_MASTER_RELS = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/theme" Target="../theme/theme1.xml"/>
</Relationships>"""


THEME = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Love Prediction Theme">
  <a:themeElements>
    <a:clrScheme name="Custom"><a:dk1><a:srgbClr val="1F2937"/></a:dk1><a:lt1><a:srgbClr val="FFFFFF"/></a:lt1><a:dk2><a:srgbClr val="333333"/></a:dk2><a:lt2><a:srgbClr val="F4F7FB"/></a:lt2><a:accent1><a:srgbClr val="E94F7A"/></a:accent1><a:accent2><a:srgbClr val="36A2EB"/></a:accent2><a:accent3><a:srgbClr val="2BB673"/></a:accent3><a:accent4><a:srgbClr val="F5A623"/></a:accent4><a:accent5><a:srgbClr val="8064A2"/></a:accent5><a:accent6><a:srgbClr val="50E3C2"/></a:accent6><a:hlink><a:srgbClr val="0563C1"/></a:hlink><a:folHlink><a:srgbClr val="954F72"/></a:folHlink></a:clrScheme>
    <a:fontScheme name="Custom"><a:majorFont><a:latin typeface="Microsoft YaHei"/><a:ea typeface="Microsoft YaHei"/></a:majorFont><a:minorFont><a:latin typeface="Microsoft YaHei"/><a:ea typeface="Microsoft YaHei"/></a:minorFont></a:fontScheme>
    <a:fmtScheme name="Custom"><a:fillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:fillStyleLst><a:lnStyleLst><a:ln w="9525"><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:ln></a:lnStyleLst><a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst><a:bgFillStyleLst><a:solidFill><a:schemeClr val="phClr"/></a:solidFill></a:bgFillStyleLst></a:fmtScheme>
  </a:themeElements>
</a:theme>"""


def slide_rels():
    return """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
</Relationships>"""


def main():
    os.makedirs("tools", exist_ok=True)
    with zipfile.ZipFile(OUT, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("[Content_Types].xml", CONTENT_TYPES)
        z.writestr("_rels/.rels", ROOT_RELS)
        z.writestr("ppt/presentation.xml", presentation_xml())
        z.writestr("ppt/_rels/presentation.xml.rels", presentation_rels())
        z.writestr("ppt/slideLayouts/slideLayout1.xml", SLIDE_LAYOUT)
        z.writestr("ppt/slideLayouts/_rels/slideLayout1.xml.rels", SLIDE_LAYOUT_RELS)
        z.writestr("ppt/slideMasters/slideMaster1.xml", SLIDE_MASTER)
        z.writestr("ppt/slideMasters/_rels/slideMaster1.xml.rels", SLIDE_MASTER_RELS)
        z.writestr("ppt/theme/theme1.xml", THEME)
        for i, slide in enumerate(SLIDES, start=1):
            z.writestr(f"ppt/slides/slide{i}.xml", slide_xml(slide, i))
            z.writestr(f"ppt/slides/_rels/slide{i}.xml.rels", slide_rels())
    print(OUT)


if __name__ == "__main__":
    main()
