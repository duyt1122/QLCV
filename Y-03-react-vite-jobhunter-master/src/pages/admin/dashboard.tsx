import { callFetchDashboardStats } from "@/config/api";
import { IAdminDashboardStats } from "@/types/backend";
import {
    BankOutlined,
    FileTextOutlined,
    ReloadOutlined,
    ScheduleOutlined,
    UserOutlined
} from "@ant-design/icons";
import { Button, Card, Col, Progress, Row, Spin, Statistic, Alert } from "antd";
import CountUp from "react-countup";
import { useCallback, useEffect, useState } from "react";

const DashboardPage = () => {
    const [stats, setStats] = useState<IAdminDashboardStats | null>(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const loadStats = useCallback(async () => {
        setLoading(true);
        setError(null);
        try {
            const response = await callFetchDashboardStats();
            if (!response.data) {
                throw new Error(response.message || "Không nhận được dữ liệu dashboard.");
            }
            setStats(response.data);
        } catch (requestError: any) {
            setError(requestError?.response?.data?.message
                ?? requestError?.message
                ?? "Không thể tải dữ liệu dashboard.");
        } finally {
            setLoading(false);
        }
    }, []);

    useEffect(() => {
        loadStats();
    }, [loadStats]);

    const cards = stats ? [
        {
            title: stats.scope === "COMPANY" ? "ỨNG VIÊN ĐÃ NỘP" : "NGƯỜI DÙNG",
            value: stats.totalUsers,
            icon: <UserOutlined />,
            color: "#4f46e5",
            background: "rgba(79, 70, 229, 0.1)"
        },
        {
            title: "VIỆC LÀM ĐANG MỞ",
            value: stats.activeJobs,
            icon: <ScheduleOutlined />,
            color: "#10b981",
            background: "rgba(16, 185, 129, 0.1)"
        },
        {
            title: "DOANH NGHIỆP",
            value: stats.totalCompanies,
            icon: <BankOutlined />,
            color: "#f59e0b",
            background: "rgba(245, 158, 11, 0.1)"
        },
        {
            title: "CV ĐÃ NỘP",
            value: stats.totalResumes,
            icon: <FileTextOutlined />,
            color: "#06b6d4",
            background: "rgba(6, 182, 212, 0.1)"
        }
    ] : [];

    const resumeStatuses = stats ? [
        { label: "Chờ xử lý", value: stats.pendingResumes, color: "#f59e0b" },
        { label: "Đang xem xét", value: stats.reviewingResumes, color: "#4f46e5" },
        { label: "Đã chấp thuận", value: stats.approvedResumes, color: "#10b981" },
        { label: "Đã từ chối", value: stats.rejectedResumes, color: "#ef4444" }
    ] : [];

    return (
        <div>
            <div style={{
                marginBottom: 24,
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
                gap: 16
            }}>
                <div>
                    <h1 style={{ fontSize: 24, fontWeight: 800, color: "#0f172a", marginBottom: 4 }}>
                        {stats?.scope === "COMPANY"
                            ? `Thống Kê ${stats.companyName ?? "Doanh Nghiệp"}`
                            : "Bảng Điều Khiển"}
                    </h1>
                    <p style={{ color: "#64748b", fontSize: 14, marginBottom: 0 }}>
                        {stats?.scope === "COMPANY"
                            ? "Thống kê ứng viên và hồ sơ thuộc các vị trí tuyển dụng của doanh nghiệp"
                            : "Số liệu được cập nhật trực tiếp từ toàn hệ thống tuyển dụng"}
                    </p>
                </div>
                <Button icon={<ReloadOutlined />} onClick={loadStats} loading={loading}>
                    Làm mới
                </Button>
            </div>

            {error && (
                <Alert
                    style={{ marginBottom: 20 }}
                    type="error"
                    showIcon
                    message="Không tải được dữ liệu dashboard"
                    description={error}
                    action={<Button size="small" onClick={loadStats}>Thử lại</Button>}
                />
            )}

            <Spin spinning={loading}>
                {stats && (
                    <>
                        <Row gutter={[20, 20]}>
                            {cards.map(card => (
                                <Col key={card.title} span={24} sm={12} lg={6}>
                                    <Card
                                        bordered={false}
                                        style={{
                                            borderRadius: 16,
                                            boxShadow: "0 4px 16px rgba(0,0,0,0.03)",
                                            border: "1px solid #e2e8f0"
                                        }}
                                    >
                                        <div style={{
                                            display: "flex",
                                            justifyContent: "space-between",
                                            alignItems: "flex-start"
                                        }}>
                                            <div>
                                                <span style={{ color: "#64748b", fontSize: 13, fontWeight: 600 }}>
                                                    {card.title}
                                                </span>
                                                <Statistic
                                                    value={card.value}
                                                    formatter={value => <CountUp end={Number(value)} separator="," />}
                                                    valueStyle={{
                                                        fontWeight: 800,
                                                        fontSize: 28,
                                                        color: "#0f172a",
                                                        marginTop: 4
                                                    }}
                                                />
                                            </div>
                                            <div style={{
                                                width: 44,
                                                height: 44,
                                                borderRadius: 12,
                                                background: card.background,
                                                color: card.color,
                                                display: "flex",
                                                alignItems: "center",
                                                justifyContent: "center",
                                                fontSize: 20
                                            }}>
                                                {card.icon}
                                            </div>
                                        </div>
                                    </Card>
                                </Col>
                            ))}
                        </Row>

                        <Row gutter={[20, 20]} style={{ marginTop: 20 }}>
                            <Col span={24} md={16}>
                                <Card
                                    title={<span style={{ fontWeight: 700, fontSize: 16 }}>Phân Bố Trạng Thái Hồ Sơ</span>}
                                    style={{ borderRadius: 16, border: "1px solid #e2e8f0" }}
                                >
                                    {resumeStatuses.map(status => {
                                        const percent = stats.totalResumes > 0
                                            ? Math.round((status.value / stats.totalResumes) * 100)
                                            : 0;
                                        return (
                                            <div key={status.label} style={{ marginBottom: 18 }}>
                                                <div style={{
                                                    display: "flex",
                                                    justifyContent: "space-between",
                                                    marginBottom: 6,
                                                    fontSize: 13.5
                                                }}>
                                                    <span style={{ fontWeight: 600, color: "#0f172a" }}>
                                                        {status.label}
                                                    </span>
                                                    <span style={{ color: status.color, fontWeight: 700 }}>
                                                        {status.value.toLocaleString()} ({percent}%)
                                                    </span>
                                                </div>
                                                <Progress percent={percent} strokeColor={status.color} showInfo={false} />
                                            </div>
                                        );
                                    })}
                                </Card>
                            </Col>
                            <Col span={24} md={8}>
                                <Card
                                    title={<span style={{ fontWeight: 700, fontSize: 16 }}>Tổng Quan Tuyển Dụng</span>}
                                    style={{ borderRadius: 16, border: "1px solid #e2e8f0" }}
                                >
                                    <Statistic title="Tổng số việc làm" value={stats.totalJobs} />
                                    <Statistic
                                        title="Việc làm đang mở"
                                        value={stats.activeJobs}
                                        style={{ marginTop: 20 }}
                                    />
                                </Card>
                            </Col>
                        </Row>
                    </>
                )}
            </Spin>
        </div>
    );
};

export default DashboardPage;
