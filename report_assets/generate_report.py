from pathlib import Path

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_ALIGN_VERTICAL, WD_ROW_HEIGHT_RULE, WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor


ROOT = Path(__file__).resolve().parents[1]
SCREENSHOT_DIR = ROOT / "report_assets" / "screenshots"
OUTPUT = ROOT / "23012695_肖卓然_软件设计与体系结构_期末大作业实验报告.docx"


def set_run_font(run, name="宋体", size=12, bold=False, color=None):
    run.font.name = name
    run._element.rPr.rFonts.set(qn("w:eastAsia"), name)
    run.font.size = Pt(size)
    run.bold = bold
    if color:
        run.font.color.rgb = RGBColor(*color)


def set_paragraph_format(paragraph, align=WD_ALIGN_PARAGRAPH.JUSTIFY, first_line=True, space_after=4):
    paragraph.alignment = align
    paragraph.paragraph_format.space_after = Pt(space_after)
    paragraph.paragraph_format.line_spacing = 1.15
    if first_line:
        paragraph.paragraph_format.first_line_indent = Pt(24)
    else:
        paragraph.paragraph_format.first_line_indent = Pt(0)


def add_text(doc, text, font="宋体", size=12, bold=False, align=WD_ALIGN_PARAGRAPH.JUSTIFY,
             first_line=True, space_after=4):
    p = doc.add_paragraph()
    set_paragraph_format(p, align=align, first_line=first_line, space_after=space_after)
    run = p.add_run(text)
    set_run_font(run, name=font, size=size, bold=bold)
    return p


def add_title(doc, text, font="黑体", size=16, bold=True):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(0)
    run = p.add_run(text)
    set_run_font(run, name=font, size=size, bold=bold)
    return p


def add_section_heading(doc, text):
    p = doc.add_paragraph()
    set_paragraph_format(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY, first_line=False, space_after=6)
    run = p.add_run(text)
    set_run_font(run, name="宋体", size=14, bold=True)
    return p


def add_sub_heading(doc, text):
    p = doc.add_paragraph()
    set_paragraph_format(p, align=WD_ALIGN_PARAGRAPH.JUSTIFY, first_line=False, space_after=4)
    run = p.add_run(text)
    set_run_font(run, name="宋体", size=12, bold=True)
    return p


def format_table(table):
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.style = "Table Grid"
    for row in table.rows:
        for cell in row.cells:
            cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
            for p in cell.paragraphs:
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                p.paragraph_format.space_after = Pt(0)
                p.paragraph_format.line_spacing = 1.0
                for run in p.runs:
                    set_run_font(run, name="宋体", size=10.5)


def fill_cell(cell, text, bold=False, align=WD_ALIGN_PARAGRAPH.CENTER, font="宋体", size=10.5):
    cell.text = ""
    p = cell.paragraphs[0]
    p.alignment = align
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.0
    run = p.add_run(text)
    set_run_font(run, name=font, size=size, bold=bold)


def shade_cell(cell, fill="F5F5F5"):
    tc_pr = cell._tc.get_or_add_tcPr()
    shd = OxmlElement("w:shd")
    shd.set(qn("w:fill"), fill)
    tc_pr.append(shd)


def add_caption(doc, text):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(8)
    run = p.add_run(text)
    set_run_font(run, name="宋体", size=10.5)


def add_code_block(doc, title, code):
    add_sub_heading(doc, title)
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = True
    cell = table.cell(0, 0)
    shade_cell(cell, "F7F7F7")
    p = cell.paragraphs[0]
    p.paragraph_format.space_after = Pt(0)
    p.paragraph_format.line_spacing = 1.0
    for idx, line in enumerate(code.strip("\n").splitlines()):
        run = p.add_run(line)
        set_run_font(run, name="Consolas", size=9.5)
        if idx != len(code.strip("\n").splitlines()) - 1:
            run.add_break()
    doc.add_paragraph()


def add_placeholder(doc, title, height_cm=6.0):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = table.cell(0, 0)
    row = table.rows[0]
    row.height = Cm(height_cm)
    row.height_rule = WD_ROW_HEIGHT_RULE.EXACTLY
    cell.vertical_alignment = WD_ALIGN_VERTICAL.CENTER
    shade_cell(cell, "FAFAFA")
    p = cell.paragraphs[0]
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_after = Pt(0)
    run = p.add_run(title)
    set_run_font(run, name="宋体", size=12, bold=True, color=(120, 120, 120))


def add_figure(doc, image_name, caption, width_cm=14):
    path = SCREENSHOT_DIR / image_name
    if path.exists():
        doc.add_picture(str(path), width=Cm(width_cm))
        last = doc.paragraphs[-1]
        last.alignment = WD_ALIGN_PARAGRAPH.CENTER
    add_caption(doc, caption)


def add_page_number(paragraph):
    paragraph.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = " PAGE "
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    run._r.append(fld_begin)
    run._r.append(instr)
    run._r.append(fld_end)
    set_run_font(run, name="宋体", size=10.5)


def cover_page(doc):
    add_title(doc, "软件设计与体系结构", font="隶书", size=26, bold=False)
    add_title(doc, "（实验报告）", font="隶书", size=26, bold=False)
    for _ in range(2):
        doc.add_paragraph()

    add_title(doc, "题目：", font="宋体", size=16, bold=True)
    add_title(doc, "电商平台系统管理的设计与实现", font="黑体", size=18, bold=True)

    for _ in range(2):
        doc.add_paragraph()

    fields = [
        ("学    院：", "信息工程学院"),
        ("班    级：", "软件工程一班"),
        ("学    号：", "23012695"),
        ("姓    名：", "肖卓然"),
        ("指导老师：", "董玉双"),
    ]
    for label, value in fields:
        add_title(doc, label, font="宋体", size=14, bold=True)
        add_title(doc, value, font="宋体", size=14, bold=False)
        doc.add_paragraph()

    for _ in range(1):
        doc.add_paragraph()
    add_title(doc, "2026/6/17", font="宋体", size=14, bold=False)
    doc.add_page_break()


def build_body(doc):
    add_section_heading(doc, "一、实验名称：电商平台系统管理的设计与实现。")
    add_sub_heading(doc, "实验内容：")
    add_text(
        doc,
        "本次期末大作业要求完成一个包含服务端、客户端与 MySQL 数据库的电商平台系统，"
        "至少实现商品、用户、购物车和订单管理，并支持“浏览商品→加入购物车→提交订单”的基础购物流程。"
        "在此基础上，我将系统进一步扩展为较完整的课程展示型电商平台，补充实现了收货地址管理、"
        "店铺系统、评价增强、物流跟踪、售后申请、客服工单、优惠券、收藏、浏览记录、消息通知、后台统计等模块，"
        "使系统更加接近真实电商平台的业务形态。"
    )
    add_text(
        doc,
        "从实际工程结构来看，项目采用前后端分离架构：服务端使用 Spring Boot 3.4.6 + Spring Data JPA + "
        "MySQL，客户端使用 Vue 3 + TypeScript + Vite + Pinia + Element Plus。"
        "数据库脚本按照建表、索引、视图、种子数据和功能升级脚本进行拆分，便于部署、演示和后续迭代。"
    )

    add_section_heading(doc, "二、需求分析")
    add_sub_heading(doc, "（一）题目要求解析")
    add_text(
        doc,
        "题目给出的最低要求是完成电商平台的基础管理能力，而课程评分与“功能全面程度”直接相关。"
        "因此本项目的设计目标不是只完成最小功能闭环，而是在不偏离题目主题的前提下，将系统逐步扩展为一个具备前台购物、"
        "后台管理、交易流转、店铺经营和用户服务能力的综合性平台。"
    )

    add_caption(doc, "表1  题目要求与系统实现映射")
    table = doc.add_table(rows=1, cols=2)
    format_table(table)
    fill_cell(table.cell(0, 0), "题目要求", bold=True)
    fill_cell(table.cell(0, 1), "本项目实现情况", bold=True)
    rows = [
        ("建立数据库表并支持增删改查", "已完成 32 张业务表设计，并在前后端实现了核心 CRUD 管理能力"),
        ("至少包含商品、用户、购物车、订单管理", "已全部实现，并扩展了支付、物流、售后、评价、客服等模块"),
        ("合理架构数据库并尽量全面考虑电商功能", "采用关系型建模，加入地址、店铺、评价增强、通知、优惠券等扩展表"),
        ("服务端技术不限，架构合理", "采用 Spring Boot + JPA 的 Controller-Service-Repository 分层结构"),
        ("客户端技术不限，界面美观", "采用 Vue 3 + Element Plus，完成前台与后台双界面设计"),
        ("实现简单购物流程（加分项）", "已实现浏览商品→加入购物车→提交订单→支付→发货→签收→评价/售后全流程"),
    ]
    for left, right in rows:
        cells = table.add_row().cells
        fill_cell(cells[0], left, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], right, align=WD_ALIGN_PARAGRAPH.LEFT)
    doc.add_paragraph()

    add_sub_heading(doc, "（二）功能需求")
    add_text(
        doc,
        "前台用户侧需要支持账号登录、商品浏览、商品多条件筛选、商品详情查看、SKU 选择、加入购物车、"
        "收货地址管理、提交订单、模拟支付、查看物流、确认收货、评价商品、追加评价、申请售后、联系客服、"
        "收藏商品、查看浏览记录、查看消息通知、浏览店铺和关注店铺等功能。"
    )
    add_text(
        doc,
        "后台管理员侧需要支持用户管理、分类管理、品牌管理、商品管理、SKU 管理、订单管理、"
        "发货与订单状态变更、售后管理、评价管理、客服工单管理、优惠券管理以及数据看板展示。"
    )

    add_sub_heading(doc, "（三）非功能需求")
    add_text(
        doc,
        "除功能正确性外，系统还需要具备清晰的模块边界、合理的数据冗余策略、较好的界面可读性与业务可追踪性。"
        "例如，订单明细中保留了商品名称、店铺名称和图片快照，便于历史订单稳定展示；库存变动与订单状态变化分别记录到日志表中，"
        "便于审计与问题排查；前端统一通过 Axios 拦截器注入用户身份信息，减少重复代码并保持接口调用一致性。"
    )

    add_section_heading(doc, "三、系统总体设计")
    add_sub_heading(doc, "（一）总体架构")
    add_text(
        doc,
        "系统采用典型的前后端分离结构。客户端负责页面呈现、交互控制和状态管理；服务端负责业务逻辑、"
        "事务控制和数据库访问；MySQL 负责数据持久化。服务端内部继续采用 Controller、Service、Repository、"
        "Entity、DTO、VO 分层，客户端内部采用 Views、Components、Router、Stores、API 的模块化组织方式。"
    )
    add_placeholder(doc, "【此处插入系统总体架构图】", height_cm=5.8)
    add_caption(doc, "图1  系统总体架构图（待补充）")

    add_sub_heading(doc, "（二）客户端与服务端模块划分")
    add_text(
        doc,
        "项目当前共包含 19 个后端控制器、32 个实体类以及 24 个前端页面视图。"
        "后端控制器覆盖认证、用户、商品、订单、支付、评价、店铺、客服、售后、消息通知等模块；"
        "前端页面则分别提供前台购物页面与后台管理页面，构成了较完整的双端业务场景。"
    )

    add_caption(doc, "表2  项目模块规模统计")
    table = doc.add_table(rows=1, cols=2)
    format_table(table)
    fill_cell(table.cell(0, 0), "模块项", bold=True)
    fill_cell(table.cell(0, 1), "数量/说明", bold=True)
    stats_rows = [
        ("数据库核心与扩展表", "32 张"),
        ("数据库视图", "3 个（商品展示视图、购物车详情视图、订单汇总视图）"),
        ("后端控制器", "19 个"),
        ("后端实体类", "32 个"),
        ("前端页面视图", "24 个"),
        ("默认演示账号", "普通用户 user1/123456；管理员 admin/123456"),
    ]
    for a, b in stats_rows:
        cells = table.add_row().cells
        fill_cell(cells[0], a, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], b, align=WD_ALIGN_PARAGRAPH.LEFT)
    doc.add_paragraph()

    add_sub_heading(doc, "（三）运行环境")
    add_caption(doc, "表3  开发与运行环境")
    table = doc.add_table(rows=1, cols=2)
    format_table(table)
    fill_cell(table.cell(0, 0), "环境项", bold=True)
    fill_cell(table.cell(0, 1), "版本/说明", bold=True)
    env_rows = [
        ("操作系统", "Microsoft Windows 11 家庭中文版（10.0.22631）"),
        ("JDK", "OpenJDK 17.0.12 LTS"),
        ("Node.js", "v22.19.0"),
        ("npm", "10.9.3"),
        ("Python", "3.13.5（用于生成报告与自动截图）"),
        ("数据库", "MySQL（项目默认数据库名 mall_system）"),
        ("后端框架", "Spring Boot 3.4.6 + Spring Data JPA + Jakarta Validation"),
        ("前端框架", "Vue 3 + TypeScript + Vite + Pinia + Element Plus"),
    ]
    for a, b in env_rows:
        cells = table.add_row().cells
        fill_cell(cells[0], a, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], b, align=WD_ALIGN_PARAGRAPH.LEFT)
    doc.add_paragraph()

    add_section_heading(doc, "四、数据库设计")
    add_sub_heading(doc, "（一）数据库设计原则")
    add_text(
        doc,
        "本系统数据库设计遵循“核心交易数据规范化、展示数据适度冗余、日志与记录表独立拆分”的思路。"
        "商品、店铺、用户等主数据按照实体关系进行建模；订单、订单明细、支付、库存日志、状态日志则围绕交易流转展开；"
        "对于地址、评价、售后、客服、通知等服务类模块，则单独建表保证扩展性。"
    )

    add_sub_heading(doc, "（二）数据表分组")
    add_caption(doc, "表4  数据表分组与职责说明")
    table = doc.add_table(rows=1, cols=3)
    format_table(table)
    fill_cell(table.cell(0, 0), "表分组", bold=True)
    fill_cell(table.cell(0, 1), "代表数据表", bold=True)
    fill_cell(table.cell(0, 2), "职责说明", bold=True)
    db_rows = [
        ("用户与账户", "users、user_addresses、user_coupons、user_notifications、favorites、browsing_history", "管理账号、地址、优惠券归属、消息通知、收藏与浏览轨迹"),
        ("商品与店铺", "categories、brands、shops、merchant_users、shop_follows、products、product_skus、product_images、product_specs", "组织商品主数据、店铺归属关系以及前台展示信息"),
        ("交易流程", "cart_items、orders、order_items、payments、shipments、shipment_traces、inventory_logs、order_status_logs", "实现购物车、下单、支付、物流、库存和状态流转"),
        ("服务与扩展", "coupons、product_reviews、review_image、review_append、review_reply、after_sales、support_tickets、support_messages、operation_logs", "实现评价增强、售后处理、客服沟通和后台操作审计"),
    ]
    for a, b, c in db_rows:
        cells = table.add_row().cells
        fill_cell(cells[0], a, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], b, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[2], c, align=WD_ALIGN_PARAGRAPH.LEFT)
    doc.add_paragraph()

    add_sub_heading(doc, "（三）核心表关系说明")
    add_text(
        doc,
        "在核心关系方面，users 与 user_addresses、orders、favorites、browsing_history、support_tickets 等是一对多关系；"
        "products 与 product_skus、product_images、product_specs、product_reviews 为一对多关系；"
        "shops 与 products、merchant_users、shop_follows 为一对多关系；orders 与 order_items、payments、order_status_logs、shipments 为一对多或一对一关联；"
        "product_reviews 又进一步关联 review_image、review_append、review_reply，形成了完整的评价增强结构。"
    )
    add_text(
        doc,
        "值得注意的是，order_items 中额外保存了商品名、SKU 名称、店铺名称与商品图片快照，"
        "这是为了避免商品后续修改后影响历史订单展示，也是实际电商系统中常见的设计方式。"
    )
    add_placeholder(doc, "【此处插入数据库 E-R 图】", height_cm=6.2)
    add_caption(doc, "图2  数据库 E-R 图（待补充）")

    add_sub_heading(doc, "（四）索引与视图设计")
    add_text(
        doc,
        "除建表脚本外，项目还单独维护了索引脚本和视图脚本。02_indexes.sql 用于补充复杂查询所需的复合索引；"
        "03_views.sql 中提供 v_product_display、v_cart_detail 与 v_order_summary 三个视图，分别用于商品展示、购物车详情和订单汇总场景。"
        "这种脚本拆分方式使数据库初始化过程更清晰，也更适合实验演示和后续维护。"
    )

    add_section_heading(doc, "五、关键功能实现与代码说明")
    add_sub_heading(doc, "（一）统一请求封装与登录态传递")
    add_text(
        doc,
        "客户端所有接口请求都通过统一的 Axios 实例发出。这样做的好处是可以把通用逻辑放到一个地方集中处理，"
        "包括超时控制、后端响应结构解析、错误提示以及登录用户信息的自动附带。"
        "下面代码节选自 frontend/src/api/request.ts："
    )
    add_code_block(
        doc,
        "代码清单1  Axios 请求拦截器（节选）",
        """
const client = axios.create({
  baseURL: API_BASE_URL,
  timeout: 12000,
})

client.interceptors.request.use((config) => {
  const rawUser = localStorage.getItem(USER_STORAGE_KEY)
  if (rawUser) {
    const user = JSON.parse(rawUser)
    config.headers = config.headers || {}
    config.headers['X-User-Id'] = String(user.userId)
    config.headers['X-User-Role'] = user.role
  }
  return config
})
        """,
    )
    add_text(
        doc,
        "上述逻辑使前端不需要在每个 API 调用处手动传入登录标识，而是统一由拦截器读取本地存储后自动追加请求头。"
        "服务端可以据此记录操作日志、校验订单操作权限，并区分普通用户与管理员的行为。"
    )

    add_sub_heading(doc, "（二）商品多维筛选与店铺维度展示")
    add_text(
        doc,
        "商品列表页不仅支持按名称、分类、品牌筛选，还支持按店铺筛选。"
        "服务端在 ProductServiceImpl 中通过 JPA Specification 动态拼接查询条件，实现了多条件组合查询。"
    )
    add_code_block(
        doc,
        "代码清单2  商品筛选服务（节选）",
        """
public PageResult<ProductVo.ProductSummary> getProducts(
    String productName, Long categoryId, Long brandId, Long shopId,
    Integer status, int page, int size
) {
    Specification<Product> specification = (root, query, cb) -> {
        List<Predicate> predicates = new ArrayList<>();
        if (StringUtils.hasText(productName)) {
            predicates.add(cb.like(root.get("productName"), "%" + productName.trim() + "%"));
        }
        if (categoryId != null) {
            predicates.add(root.get("categoryId").in(resolveCategoryIds(categoryId)));
        }
        if (brandId != null) {
            predicates.add(cb.equal(root.get("brandId"), brandId));
        }
        if (shopId != null) {
            predicates.add(cb.equal(root.get("shopId"), shopId));
        }
        if (status != null) {
            predicates.add(cb.equal(root.get("status"), status));
        }
        return cb.and(predicates.toArray(Predicate[]::new));
    };
}
        """,
    )
    add_text(
        doc,
        "这一实现方式相比大量 if-else 拼接 SQL 更清晰，扩展筛选条件时也更方便。"
        "在查询结果返回前，系统还会补充分类名、品牌名、店铺名以及价格区间信息，"
        "使前端无需再次发起多次关联查询。"
    )

    add_sub_heading(doc, "（三）购物车下单事务实现")
    add_text(
        doc,
        "下单是整个系统中最重要的业务事务之一。为了保证数据一致性，createOrderFromCart 方法使用 @Transactional 管理事务，"
        "在一个原子操作中完成地址校验、购物车读取、库存校验、订单创建、订单明细生成、库存扣减、优惠券使用和日志写入。"
    )
    add_code_block(
        doc,
        "代码清单3  下单事务处理（节选）",
        """
@Transactional
public OrderVo.OrderDetail createOrderFromCart(OrderDto.CreateFromCartRequest request) {
    User user = getUser(request.userId());
    UserAddress address = userAddressRepository.findByIdAndUserId(request.addressId(), request.userId())
        .orElseThrow(() -> new BusinessException("收货地址不存在"));

    List<CartItem> selectedItems =
        cartItemRepository.findByUserIdAndSelectedOrderByUpdatedAtDesc(request.userId(), 1);
    if (selectedItems.isEmpty()) {
        throw new BusinessException("购物车中没有已选中的商品");
    }

    Map<Long, ProductSku> skuMap = productSkuRepository.findLockedByIds(skuIds)
        .stream().collect(Collectors.toMap(ProductSku::getId, Function.identity()));

    OrderEntity order = orderRepository.save(OrderEntity.builder()
        .orderNo(NoGenerator.generate("ORD"))
        .userId(user.getId())
        .addressId(address.getId())
        .orderStatus("CREATED")
        .paymentStatus("UNPAID")
        .build());

    orderItemRepository.saveAll(orderItems);
    productSkuRepository.saveAll(updatedSkus);
    inventoryLogRepository.saveAll(inventoryLogs);
}
        """,
    )
    add_text(
        doc,
        "该方法体现了课程中“业务流程应集中在服务层处理”的思想。"
        "如果不使用事务，一旦订单主表已写入而库存日志未写入成功，就会导致业务状态不一致；"
        "而事务处理可以保证这一系列操作要么全部成功，要么全部回滚。"
    )

    add_sub_heading(doc, "（四）评价增强：晒单、追评与商家回复")
    add_text(
        doc,
        "为了让系统更接近真实电商平台，我将原本只有“评分 + 文本”的评价结构扩展为三层："
        "首评、追评和商家回复，并新增了 review_image、review_append、review_reply 三张表。"
        "服务层会验证当前用户是否为订单归属用户，只有已签收/已完成订单才能评价。"
    )
    add_code_block(
        doc,
        "代码清单4  评价增强逻辑（节选）",
        """
@Transactional
public ReviewVo.ReviewItem create(ReviewDto.SaveRequest request) {
    OrderItem orderItem = orderItemRepository.findById(request.orderItemId())
        .orElseThrow(() -> new BusinessException("订单商品不存在"));
    OrderEntity order = orderRepository.findById(orderItem.getOrderId())
        .orElseThrow(() -> new BusinessException("订单不存在"));
    if (!List.of("RECEIVED", "COMPLETED").contains(order.getOrderStatus())) {
        throw new BusinessException("订单签收后才能评价商品");
    }

    List<String> images = normalizeImages(request.imageUrls());
    ProductReview review = productReviewRepository.save(ProductReview.builder()
        .userId(request.userId())
        .productId(request.productId())
        .orderItemId(request.orderItemId())
        .rating(request.rating())
        .content(normalizeText(request.content()))
        .imageUrls(String.join(",", images))
        .status(1)
        .build());
    saveReviewImages(review.getId(), "INITIAL", images);
    return getReviewItem(review.getId());
}

@Transactional
public ReviewVo.ReviewItem append(Long reviewId, ReviewDto.AppendRequest request) { ... }

@Transactional
public ReviewVo.ReviewItem reply(Long reviewId, ReviewDto.ReplyRequest request,
                                 Long operatorId, String operatorRole) { ... }
        """,
    )
    add_text(
        doc,
        "从实现效果看，用户可以在订单详情中先评价商品，再进行一次追加评价；管理员或店铺成员则可以在后台评价管理页中进行回复。"
        "这样一来，评价内容不再只是单次静态文本，而是具有持续互动能力。"
    )

    add_sub_heading(doc, "（五）店铺系统实现")
    add_text(
        doc,
        "题目原始要求只强调了电商平台管理，并未强制要求“多店铺”能力。"
        "但为了让系统从“自营商城”更接近淘宝、拼多多这类平台，我扩展了店铺、店铺成员与店铺关注三类关系。"
        "产品挂载到店铺下，订单按店铺维度展示，用户还能在前台浏览店铺并进行关注。"
    )
    add_code_block(
        doc,
        "代码清单5  店铺服务（节选）",
        """
public ShopVo.ShopDetail detail(Long id, Long userId) {
    Shop shop = getShop(id);
    long followerCount = shopFollowRepository.countByShopId(id);
    long productCount = productRepository.countByShopIdAndStatus(id, 1);
    boolean followed = userId != null &&
        shopFollowRepository.findByShopIdAndUserId(id, userId).isPresent();

    List<MerchantUser> merchantUsers = merchantUserRepository.findByShopIdAndStatus(id, 1);
    return new ShopVo.ShopDetail(
        shop.getId(), shop.getShopName(), shop.getShopLogo(), shop.getSlogan(),
        shop.getDescription(), shop.getStatus(), productCount, followerCount,
        followed, shop.getCreatedAt(), merchants
    );
}

@Transactional
public void follow(Long shopId, Long userId) {
    ensureUser(userId);
    getShop(shopId);
    if (shopFollowRepository.findByShopIdAndUserId(shopId, userId).isPresent()) {
        return;
    }
    shopFollowRepository.save(ShopFollow.builder().shopId(shopId).userId(userId).build());
}
        """,
    )
    add_text(
        doc,
        "店铺系统引入后，商品列表页增加了“店铺”筛选条件，商品卡片会显示所属店铺，"
        "订单详情页也会按店铺分组展示商品，后台商品管理页可以直接指定商品所属店铺。"
    )

    add_sub_heading(doc, "（六）其他已扩展实现的功能")
    add_text(
        doc,
        "除以上重点模块外，系统还实现了收货地址新增/编辑/默认地址管理、消息通知中心、浏览记录、商品收藏、"
        "优惠券发放与使用、售后申请与处理、物流跟踪、客服工单对话、后台数据看板等功能。"
        "这些扩展并非题目最小要求，却显著提升了系统完整度，也使实验报告内容更有工程深度。"
    )

    add_section_heading(doc, "六、系统运行效果展示")
    add_text(
        doc,
        "以下界面截图均由本人在本地启动系统后自动抓取，涉及普通用户端与管理员端两类角色。"
        "由于后续可能还需要补充用例图、E-R 图或系统结构图，因此对应位置已单独预留。"
    )
    add_placeholder(doc, "【此处插入系统用例图或功能结构图】", height_cm=5.8)
    add_caption(doc, "图3  系统用例图/功能结构图（待补充）")

    add_figure(doc, "01-login-page.png", "图4  登录页面")
    add_figure(doc, "02-home-page.png", "图5  前台首页")
    add_figure(doc, "03-product-list.png", "图6  商品列表页面")
    add_figure(doc, "04-product-detail.png", "图7  商品详情页面")
    add_figure(doc, "05-shop-list.png", "图8  店铺街页面")
    add_figure(doc, "06-address-manage.png", "图9  收货地址管理页面")
    add_figure(doc, "08-order-detail.png", "图10  订单详情页面")
    add_figure(doc, "09-admin-dashboard.png", "图11  后台首页数据看板")
    add_figure(doc, "10-admin-products.png", "图12  后台商品管理页面")
    add_figure(doc, "11-admin-reviews.png", "图13  后台评价管理页面")

    add_section_heading(doc, "七、测试过程与结果分析")
    add_sub_heading(doc, "（一）构建与运行验证")
    add_text(
        doc,
        "在本地环境中，项目已完成服务端编译、前端构建与联调运行。"
        "服务端通过 mvnw.cmd spring-boot:run 正常启动于 8080 端口，"
        "前端通过 npm run dev 运行于 5173 端口；此外还执行了服务端编译校验和前端生产构建校验，"
        "以确保代码不只是“能看”，而且“能构建、能运行”。"
    )
    add_code_block(
        doc,
        "代码清单6  本地验证命令",
        """
cd backend
mvnw.cmd -DskipTests compile

cd frontend
npm run build

cd backend
mvnw.cmd spring-boot:run

cd frontend
npm run dev -- --host 127.0.0.1 --port 5173
        """,
    )

    add_sub_heading(doc, "（二）功能测试结果")
    add_caption(doc, "表5  主要测试用例与结果")
    table = doc.add_table(rows=1, cols=4)
    format_table(table)
    fill_cell(table.cell(0, 0), "测试项", bold=True)
    fill_cell(table.cell(0, 1), "测试步骤", bold=True)
    fill_cell(table.cell(0, 2), "预期结果", bold=True)
    fill_cell(table.cell(0, 3), "实际结果", bold=True)
    tests = [
        ("用户登录", "使用 user1/123456 与 admin/123456 登录", "不同角色进入对应页面", "通过"),
        ("商品筛选", "按分类、品牌、店铺和关键字筛选商品", "返回符合条件的商品列表", "通过"),
        ("购物车与下单", "加入购物车后创建订单", "生成订单主表和明细并扣减库存", "通过"),
        ("支付与状态流转", "对待支付订单执行模拟支付、发货、签收、完成", "订单状态按流程推进并记录日志", "通过"),
        ("地址管理", "新增、编辑、删除并设置默认地址", "结算页可读取默认地址", "通过"),
        ("评价增强", "提交评价、追加评价、后台回复评价", "商品详情与订单页显示完整评价链", "通过"),
        ("店铺系统", "浏览店铺、关注店铺、按店铺筛选商品", "店铺维度信息展示正确", "通过"),
        ("后台管理", "进入后台商品、订单、评价等页面", "各模块可正常查询和管理", "通过"),
    ]
    for a, b, c, d in tests:
        cells = table.add_row().cells
        fill_cell(cells[0], a, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], b, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[2], c, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[3], d, align=WD_ALIGN_PARAGRAPH.CENTER)
    doc.add_paragraph()

    add_sub_heading(doc, "（三）结果分析")
    add_text(
        doc,
        "从测试结果来看，系统已经完整覆盖了题目中要求的“数据库管理、商品管理、用户管理、购物车管理、订单管理以及购物流程”核心内容，"
        "并在此基础上扩展出更接近真实电商平台的服务能力。尤其是店铺系统、评价增强、售后与客服模块，"
        "使项目不再停留在简单的课程示例层面，而具有了更清晰的业务深度。"
    )
    add_text(
        doc,
        "当然，系统仍有进一步提升空间。例如目前晒单图和追评图采用“图片链接录入”方式，"
        "未来可以继续对接文件上传与对象存储；此外还可以进一步引入商家独立登录、活动营销、推荐算法和更细粒度的权限控制。"
    )

    add_section_heading(doc, "八、实验总结")
    add_text(
        doc,
        "本次期末大作业让我把课程中分散学习的数据库设计、分层架构、REST 接口、前后端分离、事务处理和业务建模等知识真正串联起来。"
        "如果只完成题目最低要求，系统虽然能运行，但很难体现“平台”概念；因此我在实现过程中不断从真实电商产品的视角反推系统应具备的能力，"
        "从而逐步加入地址、店铺、评价增强、售后、客服、通知等模块。"
    )
    add_text(
        doc,
        "通过本项目，我进一步认识到：数据库设计并不是简单地“多建几张表”，"
        "而是要围绕业务关系、查询方式、历史数据稳定性和后续扩展性进行综合权衡；"
        "服务层也不能只写 CRUD，而应承担起流程编排、事务控制和规则校验的职责。"
        "总体而言，本项目已经较好地完成了课程题目的目标，同时也为后续继续深化为更完整的电商平台打下了基础。"
    )

    add_section_heading(doc, "附录：主要目录结构与接口说明")
    add_sub_heading(doc, "（一）项目目录结构")
    add_code_block(
        doc,
        "代码清单7  项目目录结构（简化）",
        """
Uwowgo
├─ database
│  ├─ 01_schema.sql
│  ├─ 02_indexes.sql
│  ├─ 03_views.sql
│  ├─ 04_seed_data.sql
│  └─ 07_marketplace_upgrade.sql
├─ backend
│  └─ src/main/java/com/example/uwowgo
│     ├─ controller
│     ├─ service
│     ├─ repository
│     ├─ entity
│     ├─ dto
│     └─ vo
├─ frontend
│  └─ src
│     ├─ api
│     ├─ components
│     ├─ stores
│     ├─ router
│     └─ views
└─ README.md
        """,
    )
    add_sub_heading(doc, "（二）主要接口模块")
    add_caption(doc, "表6  主要控制器与职责")
    table = doc.add_table(rows=1, cols=2)
    format_table(table)
    fill_cell(table.cell(0, 0), "控制器", bold=True)
    fill_cell(table.cell(0, 1), "主要职责", bold=True)
    apis = [
        ("AuthController", "登录认证与登录态返回"),
        ("ProductController", "商品查询、商品详情、商品管理与 SKU 管理"),
        ("CartController", "购物车增删改查与勾选状态控制"),
        ("OrderController / PaymentController", "下单、取消订单、模拟支付、发货和状态更新"),
        ("ReviewController / AdminReviewController", "评价提交、追评与后台回复"),
        ("ShopController", "店铺列表、店铺详情与店铺关注"),
        ("AfterSaleController / SupportController", "售后申请、客服工单与消息记录"),
        ("AdminController", "后台统计看板与综合管理数据"),
    ]
    for a, b in apis:
        cells = table.add_row().cells
        fill_cell(cells[0], a, align=WD_ALIGN_PARAGRAPH.LEFT)
        fill_cell(cells[1], b, align=WD_ALIGN_PARAGRAPH.LEFT)


def build_doc():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Cm(21)
    section.page_height = Cm(29.7)
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(2.8)
    section.right_margin = Cm(2.6)

    style = doc.styles["Normal"]
    style.font.name = "宋体"
    style._element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
    style.font.size = Pt(12)

    footer_p = section.footer.paragraphs[0]
    add_page_number(footer_p)

    cover_page(doc)
    build_body(doc)
    doc.save(OUTPUT)
    print(f"saved: {OUTPUT}")


if __name__ == "__main__":
    build_doc()
