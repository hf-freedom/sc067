import React, { useState, useEffect } from 'react';
import { 
  Card, 
  Table, 
  Tabs, 
  Statistic, 
  Row, 
  Col, 
  Tag, 
  Button, 
  message,
  Typography,
  Divider,
  Descriptions,
  List,
  Space
} from 'antd';
import { 
  ReloadOutlined, 
  PlayCircleOutlined,
  CalendarOutlined,
  TeamOutlined,
  FileTextOutlined,
  ShoppingOutlined,
  DollarOutlined,
  BarChartOutlined
} from '@ant-design/icons';
import { reportApi, eventApi, participantApi } from '../services/api';
import dayjs from 'dayjs';

const { TabPane } = Tabs;
const { Title, Text } = Typography;

const Reports = () => {
  const [loading, setLoading] = useState(false);
  const [dashboardData, setDashboardData] = useState({});
  const [eventBudgetReport, setEventBudgetReport] = useState([]);
  const [supplierReport, setSupplierReport] = useState([]);
  const [expenseReport, setExpenseReport] = useState([]);
  const [attendanceReport, setAttendanceReport] = useState([]);
  const [materialReport, setMaterialReport] = useState([]);
  const [budgetSummary, setBudgetSummary] = useState({});
  const [taskResults, setTaskResults] = useState([]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [
        dashboardRes,
        budgetRes,
        supplierRes,
        expenseRes,
        attendanceRes,
        materialRes,
        summaryRes,
        tasksRes
      ] = await Promise.all([
        reportApi.getDashboard(),
        reportApi.getEventBudget(),
        reportApi.getSupplierPerformance(),
        reportApi.getExpense(),
        reportApi.getAttendance(),
        reportApi.getMaterial(),
        reportApi.getBudgetSummary(),
        reportApi.getTaskResults()
      ]);
      
      setDashboardData(dashboardRes.data);
      setEventBudgetReport(budgetRes.data);
      setSupplierReport(supplierRes.data);
      setExpenseReport(expenseRes.data);
      setAttendanceReport(attendanceRes.data);
      setMaterialReport(materialRes.data);
      setBudgetSummary(summaryRes.data);
      setTaskResults(tasksRes.data);
    } catch (error) {
      message.error('获取报表数据失败');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const runTasks = async () => {
    try {
      await reportApi.runTasks();
      message.success('定时任务已执行');
      fetchData();
    } catch (error) {
      message.error('执行任务失败');
      console.error(error);
    }
  };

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

  const getServiceTypeTag = (type) => {
    const typeMap = {
      'CATERING': { color: 'orange', text: '餐饮' },
      'VENUE': { color: 'blue', text: '场地' },
      'GIFT': { color: 'purple', text: '礼品' },
      'EQUIPMENT': { color: 'green', text: '设备' }
    };
    const t = typeMap[type] || { color: 'default', text: type };
    return <Tag color={t.color}>{t.text}</Tag>;
  };

  const getMaterialTypeTag = (type) => {
    const typeMap = {
      'CATERING': { color: 'orange', text: '餐饮' },
      'VENUE': { color: 'blue', text: '场地' },
      'GIFT': { color: 'purple', text: '礼品' },
      'EQUIPMENT': { color: 'green', text: '设备' }
    };
    const t = typeMap[type] || { color: 'default', text: type };
    return <Tag color={t.color}>{t.text}</Tag>;
  };

  const budgetColumns = [
    { title: '活动主题', dataIndex: 'theme', key: 'theme' },
    { title: '状态', dataIndex: 'status', key: 'status', render: (s) => getStatusTag(s) },
    { title: '总预算', dataIndex: 'totalBudget', key: 'totalBudget', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '已占用', dataIndex: 'occupiedBudget', key: 'occupiedBudget', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '预计人数', dataIndex: 'expectedParticipants', key: 'expectedParticipants' },
    { title: '已报名', dataIndex: 'registeredParticipants', key: 'registeredParticipants' },
    { title: '已签到', dataIndex: 'checkInCount', key: 'checkInCount' },
    { title: '预算使用率', dataIndex: 'budgetUsageRate', key: 'budgetUsageRate' },
  ];

  const supplierColumns = [
    { title: '供应商名称', dataIndex: 'name', key: 'name' },
    { title: '服务类型', dataIndex: 'serviceType', key: 'serviceType', render: (t) => getServiceTypeTag(t) },
    { title: '状态', dataIndex: 'status', key: 'status' },
    { title: '报价', dataIndex: 'quotedPrice', key: 'quotedPrice', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '实际价格', dataIndex: 'actualPrice', key: 'actualPrice', render: (v) => v ? `¥${v.toLocaleString()}` : '-' },
    { title: '评分', dataIndex: 'rating', key: 'rating' },
    { title: '联系人', dataIndex: 'contactPerson', key: 'contactPerson' },
    { title: '关联活动', dataIndex: 'eventName', key: 'eventName' },
  ];

  const expenseColumns = [
    { title: '费用单号', dataIndex: 'formNo', key: 'formNo' },
    { title: '状态', dataIndex: 'status', key: 'status' },
    { title: '活动', dataIndex: 'eventName', key: 'eventName' },
    { title: '供应商', dataIndex: 'supplierName', key: 'supplierName' },
    { title: '报价金额', dataIndex: 'quotedAmount', key: 'quotedAmount', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '申请金额', dataIndex: 'claimedAmount', key: 'claimedAmount', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '审批金额', dataIndex: 'approvedAmount', key: 'approvedAmount', render: (v) => v ? `¥${v.toLocaleString()}` : '-' },
  ];

  const materialColumns = [
    { title: '物料名称', dataIndex: 'name', key: 'name' },
    { title: '类型', dataIndex: 'type', key: 'type', render: (t) => getMaterialTypeTag(t) },
    { title: '状态', dataIndex: 'status', key: 'status' },
    { title: '单价', dataIndex: 'unitPrice', key: 'unitPrice', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '数量', dataIndex: 'quantity', key: 'quantity' },
    { title: '总价', dataIndex: 'totalPrice', key: 'totalPrice', render: (v) => `¥${v?.toLocaleString() || 0}` },
    { title: '活动', dataIndex: 'eventName', key: 'eventName' },
    { title: '供应商', dataIndex: 'supplierName', key: 'supplierName' },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>报表分析</h2>
        <Space>
          <Button 
            icon={<PlayCircleOutlined />} 
            onClick={runTasks}
          >
            执行定时任务
          </Button>
          <Button 
            icon={<ReloadOutlined />} 
            onClick={fetchData}
            loading={loading}
          >
            刷新数据
          </Button>
        </Space>
      </div>

      <Card title="概览统计" size="small" style={{ marginBottom: 16 }}>
        <Row gutter={[16, 16]}>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="总活动数"
              value={dashboardData.totalEvents || 0}
              prefix={<CalendarOutlined />}
            />
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="进行中"
              value={dashboardData.ongoingEvents || 0}
              valueStyle={{ color: '#1890ff' }}
            />
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="已完成"
              value={dashboardData.completedEvents || 0}
              valueStyle={{ color: '#52c41a' }}
            />
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="总供应商"
              value={dashboardData.totalSuppliers || 0}
              prefix={<TeamOutlined />}
            />
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="总参与人数"
              value={dashboardData.totalParticipants || 0}
              prefix={<TeamOutlined />}
            />
          </Col>
          <Col xs={12} sm={8} lg={4}>
            <Statistic
              title="总预算"
              value={dashboardData.totalBudget?.toLocaleString() || 0}
              prefix="¥"
              valueStyle={{ color: '#722ed1' }}
            />
          </Col>
        </Row>
      </Card>

      <Card title="预算汇总" size="small" style={{ marginBottom: 16 }}>
        <Row gutter={[16, 16]}>
          <Col xs={12} sm={8}>
            <Statistic
              title="总预算"
              value={budgetSummary.totalBudget?.toLocaleString() || 0}
              prefix="¥"
              valueStyle={{ color: '#1890ff' }}
            />
          </Col>
          <Col xs={12} sm={8}>
            <Statistic
              title="已占用预算"
              value={budgetSummary.occupiedBudget?.toLocaleString() || 0}
              prefix="¥"
              valueStyle={{ color: '#52c41a' }}
            />
          </Col>
          <Col xs={12} sm={8}>
            <Statistic
              title="已批准预算"
              value={budgetSummary.approvedBudget?.toLocaleString() || 0}
              prefix="¥"
              valueStyle={{ color: '#722ed1' }}
            />
          </Col>
          <Col xs={12} sm={8}>
            <Statistic
              title="总申请金额"
              value={budgetSummary.totalClaimedAmount?.toLocaleString() || 0}
              prefix="¥"
            />
          </Col>
          <Col xs={12} sm={8}>
            <Statistic
              title="已审批金额"
              value={budgetSummary.totalApprovedAmount?.toLocaleString() || 0}
              prefix="¥"
              valueStyle={{ color: '#52c41a' }}
            />
          </Col>
          <Col xs={12} sm={8}>
            <Statistic
              title="总报价金额"
              value={budgetSummary.totalQuotedAmount?.toLocaleString() || 0}
              prefix="¥"
            />
          </Col>
        </Row>
      </Card>

      <Tabs defaultActiveKey="1">
        <TabPane tab="活动预算报表" key="1">
          <Table
            columns={budgetColumns}
            dataSource={eventBudgetReport}
            rowKey="eventId"
            loading={loading}
            scroll={{ x: 1200 }}
            size="small"
          />
        </TabPane>

        <TabPane tab="供应商绩效报表" key="2">
          <Table
            columns={supplierColumns}
            dataSource={supplierReport}
            rowKey="supplierId"
            loading={loading}
            scroll={{ x: 1200 }}
            size="small"
          />
        </TabPane>

        <TabPane tab="费用报表" key="3">
          <Table
            columns={expenseColumns}
            dataSource={expenseReport}
            rowKey="expenseFormId"
            loading={loading}
            scroll={{ x: 1200 }}
            size="small"
          />
        </TabPane>

        <TabPane tab="签到报表" key="4">
          {attendanceReport.map((event, index) => (
            <Card 
              key={index} 
              size="small" 
              title={event.theme}
              style={{ marginBottom: 16 }}
            >
              <Row gutter={16}>
                <Col span={6}>
                  <Statistic title="预计人数" value={event.expectedParticipants} />
                </Col>
                <Col span={6}>
                  <Statistic title="已报名" value={event.registeredCount} />
                </Col>
                <Col span={6}>
                  <Statistic title="已签到" value={event.checkInCount} valueStyle={{ color: '#52c41a' }} />
                </Col>
                <Col span={6}>
                  <Statistic title="签到率" value={event.checkInRate} />
                </Col>
              </Row>
              
              {event.participants && event.participants.length > 0 && (
                <>
                  <Divider>签到明细</Divider>
                  <List
                    size="small"
                    bordered
                    dataSource={event.participants}
                    renderItem={p => (
                      <List.Item>
                        <List.Item.Meta
                          title={`${p.name} - ${p.phone}`}
                          description={`公司: ${p.company || '-'} | 职位: ${p.position || '-'}`}
                        />
                        <Space>
                          <Tag>{p.status}</Tag>
                          {p.checkedIn ? (
                            <Tag color="green">已签到 {p.checkInTime ? dayjs(p.checkInTime).format('HH:mm') : ''}</Tag>
                          ) : (
                            <Tag color="orange">未签到</Tag>
                          )}
                        </Space>
                      </List.Item>
                    )}
                  />
                </>
              )}
            </Card>
          ))}
        </TabPane>

        <TabPane tab="物料报表" key="5">
          <Table
            columns={materialColumns}
            dataSource={materialReport}
            rowKey="materialId"
            loading={loading}
            scroll={{ x: 1200 }}
            size="small"
          />
        </TabPane>

        <TabPane tab="定时任务记录" key="6">
          <List
            size="small"
            bordered
            dataSource={taskResults.slice(-20).reverse()}
            renderItem={item => (
              <List.Item>
                <List.Item.Meta
                  title={item.taskName}
                  description={`执行时间: ${item.executeTime ? dayjs(item.executeTime).format('YYYY-MM-DD HH:mm:ss') : '-'}`}
                />
                <Space>
                  <Tag>{item.result}</Tag>
                  <Text type="secondary">影响数量: {item.affectedCount}</Text>
                </Space>
              </List.Item>
            )}
          />
        </TabPane>
      </Tabs>
    </div>
  );
};

export default Reports;
