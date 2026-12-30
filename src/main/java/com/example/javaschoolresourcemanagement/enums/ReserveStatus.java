package com.example.javaschoolresourcemanagement.enums;

/**
 * 预约状态枚举（固定 4 种合法状态，禁止自由字符串）
 * <p>
 * 状态机规则（其余跨状态变更一律非法）：
 * PENDING → PASS   审核通过
 * PENDING → REJECT 审核驳回
 * PENDING → CANCEL 未审核前用户主动取消
 * PASS    → CANCEL 已通过的预约，用户可撤销
 *
 * @author 12421
 */
public enum ReserveStatus {

    /** 待审核：用户刚提交，等待管理员处理 */
    PENDING("待审核"),

    /** 已通过：管理员审核通过，对应资源被置为占用 */
    PASS("已通过"),

    /** 已驳回：管理员审核驳回，驳回原因记在预约记录里 */
    REJECT("已驳回"),

    /** 已取消：用户主动取消（待审核或已通过状态下均可发起） */
    CANCEL("已取消");

    /** 中文显示名，直接用于界面与日志 */
    private final String label;

    ReserveStatus(String label) {
        this.label = label;
    }

    /**
     * @return 中文显示名
     */
    public String getLabel() {
        return label;
    }

    /**
     * 判断当前状态是否允许流转到目标状态（状态机核心规则）
     *
     * @param target 目标状态
     * @return true 表示流转合法
     */
    public boolean canTransitTo(ReserveStatus target) {
        if (target == null) {
            return false;
        }
        return switch (this) {
            case PENDING -> target == PASS || target == REJECT || target == CANCEL;
            case PASS -> target == CANCEL;
            // 已驳回、已取消为终态，禁止任何再次流转
            case REJECT, CANCEL -> false;
        };
    }

    /**
     * 当前状态是否允许用户取消预约（待审核、已通过可取消；驳回、取消不可取消）
     */
    public boolean isCancelable() {
        return this == PENDING || this == PASS;
    }
}
