import React, { useState, useEffect } from 'react';
import { Row, Col, Card, Statistic, Table, Tag, message, Space, Button, Typography, Divider } from 'antd';
import { 
  CalendarOutlined, 
  TeamOutlined, 
  FileTextOutlined, 
  DollarOutlined,
  CheckCircleOutlined,
  WarningOutlined,
  ReloadOutlined
} from '@ant-design/icons';
import { reportApi, eventApi, expenseFormApi } from '../services/api';
import dayjs from 'dayjs';

const { Title } = Typography;

const Dashboard = () => {
  const [loading, setLoading] = useState(false);
  const [dashboardData, setDashboardData] = useState({});
  const [recentEvents, setRecentEvents] = useState([]);
  const [alerts, setAlerts] = useState({});

  const fetchDashboardData = async () => {
    setLoading(true);
    try {
      const [dashboardRes, eventsRes, alertsRes] = await Promise.all([
        reportApi.getDashboard(),
        eventApi.getAll(),
        reportApi.getAlerts()
      ]);
      
      setDashboardData(dashboardRes.data);
      setRecentEvents(eventsRes.data.slice(0, 10));
      setAlerts(alertsRes.data);
    } catch (error) {
      message.error('获取仪表盘数据失败');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const getStatusTag = (status) => {
    const statusMap = {
      'DRAFT': { color: 'default', text: '草稿' },
      'PENDING_APPROVAL': { color: 'orange', text: '待审批' },
      'APPROVED': { color: 'green', text: '已审批' },
      'ONGOING': { color: 'blue', text: '进行中' },
      'COMPLETED': { color: 'purple', text: '已完成' },
      'CANCELLED': { color: 'red', text: '已取消' }
    };
    const s = statusMap[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const eventColumns = [
    {
      title: '活动主题',
      dataIndex: 'theme',
      key: 'theme',
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => getStatusTag(status),
    },
    {
      title: '总预算',
      dataIndex: 'totalBudget',
      key: 'totalBudget',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
    },
    {
      title: '已占用',
      dataIndex: 'occupiedBudget',
      key: 'occupiedBudget',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
    },
    {
      title: '开始时间',
      dataIndex: 'startTime',
      key: 'startTime',
      render: (val) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
    },
  ];

  const statCards = [
    { 
      title: '总活动数', 
      value: dashboardData.totalEvents || 0, 
      icon: <CalendarOutlined />, 
      color: '#1890ff' 
    },
    { 
      title: '进行中活动', 
      value: dashboardData.ongoingEvents || 0, 
      icon: <TeamOutlined />, 
      color: '#52c41a' 
    },
    { 
      title: '待审批费用单', 
      value: dashboardData.pendingExpenseForms || 0, 
      icon: <FileTextOutlined />, 
      color: '#faad14' 
    },
    { 
      title: '总预算金额', 
      value: `¥${(dashboardData.totalBudget || 0).toLocaleString()}`, 
      icon: <DollarOutlined />, 
      color: '#722ed1' 
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 24 }}>
        <Title level={3} style={{ margin: 0 }}>仪表盘</Title>
        <Button 
          type="primary" 
          icon={<ReloadOutlined />} 
          onClick={fetchDashboardData}
          loading={loading}
        >
          刷新数据
        </Button>
      </div>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        {statCards.map((card, index) => (
          <Col xs={24} sm={12} lg={6} key={index}>
            <Card className="stat-card">
              <Statistic
                title={card.title}
                value={card.value}
                prefix={
                  <div style={{ 
                    fontSize: 24, 
                    color: card.color,
                    display: 'inline-flex',
                    alignItems: 'center'
                  }}>
                    {card.icon}
                  </div>
                }
              />
            </Card>
          </Col>
        ))}
      </Row>

      <Divider>统计数据</Divider>

      <Row gutter={[16, 16]}>
        <Col xs={24} lg={12}>
          <Card title="活动状态统计" size="small">
            <Row gutter={[16, 16]}>
              <Col span={8}>
                <Statistic 
                  title="草稿" 
                  value={dashboardData.draftEvents || 0}
                  valueStyle={{ color: '#d9d9d9' }}
                />
              </Col>
              <Col span={8}>
                <Statistic 
                  title="待审批" 
                  value={dashboardData.pendingApprovalEvents || 0}
                  valueStyle={{ color: '#faad14' }}
                />
              </Col>
              <Col span={8}>
                <Statistic 
                  title="已审批" 
                  value={dashboardData.approvedEvents || 0}
                  valueStyle={{ color: '#52c41a' }}
                />
              </Col>
              <Col span={8}>
                <Statistic 
                  title="已完成" 
                  value={dashboardData.completedEvents || 0}
                  valueStyle={{ color: '#722ed1' }}
                />
              </Col>
              <Col span={8}>
                <Statistic 
                  title="已取消" 
                  value={dashboardData.cancelledEvents || 0}
                  valueStyle={{ color: '#ff4d4f' }}
                />
              </Col>
              <Col span={8}>
                <Statistic 
                  title="已签到人数" 
                  value={dashboardData.checkedInParticipants || 0}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Col>
            </Row>
          </Card>
        </Col>
        <Col xs={24} lg={12}>
          <Card title="预算与已占用" size="small">
            <Row gutter={[16, 16]}>
              <Col span={12}>
                <Statistic 
                  title="总预算" 
                  value={`¥${(dashboardData.totalBudget || 0).toLocaleString()}`}
                  valueStyle={{ color: '#1890ff' }}
                />
              </Col>
              <Col span={12}>
                <Statistic 
                  title="已占用预算" 
                  value={`¥${(dashboardData.occupiedBudget || 0).toLocaleString()}`}
                  valueStyle={{ color: '#52c41a' }}
                />
              </Col>
              <Col span={12}>
                <Statistic 
                  title="总供应商数" 
                  value={dashboardData.totalSuppliers || 0}
                />
              </Col>
              <Col span={12}>
                <Statistic 
                  title="总参与人数" 
                  value={dashboardData.totalParticipants || 0}
                />
              </Col>
            </Row>
          </Card>
        </Col>
      </Row>

      <Divider>最近活动</Divider>

      <Card title="活动列表" size="small" style={{ marginTop: 16 }}>
        <Table
          columns={eventColumns}
          dataSource={recentEvents}
          rowKey="id"
          loading={loading}
          pagination={false}
          size="small"
        />
      </Card>

      {(alerts.pendingExpenseForms?.length > 0 || alerts.overBudgetExpenseForms?.length > 0) && (
        <>
          <Divider>系统预警</Divider>
          <Card title="预警信息" size="small" style={{ marginTop: 16 }}>
            {alerts.pendingExpenseForms?.length > 0 && (
              <div style={{ marginBottom: 12 }}>
                <Space>
                  <WarningOutlined style={{ color: '#faad14', fontSize: 18 }} />
                  <span>存在 <b>{alerts.pendingExpenseForms.length}</b> 个待审核的费用单</span>
                </Space>
              </div>
            )}
            {alerts.overBudgetExpenseForms?.length > 0 && (
              <div>
                <Space>
                  <WarningOutlined style={{ color: '#ff4d4f', fontSize: 18 }} />
                  <span>存在 <b>{alerts.overBudgetExpenseForms.length}</b> 个超预算的费用单需要复核</span>
                </Space>
              </div>
            )}
          </Card>
        </>
      )}
    </div>
  );
};

export default Dashboard;
