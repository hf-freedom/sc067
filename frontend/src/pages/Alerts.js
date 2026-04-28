import React, { useState, useEffect } from 'react';
import { 
  Card, 
  List, 
  Tag, 
  Button, 
  message,
  Space,
  Typography,
  Alert,
  Descriptions,
  Statistic,
  Row,
  Col,
  Divider
} from 'antd';
import { 
  ReloadOutlined, 
  WarningOutlined, 
  CheckCircleOutlined,
  ExclamationCircleOutlined,
  PlayCircleOutlined,
  CalendarOutlined,
  FileTextOutlined,
  TeamOutlined
} from '@ant-design/icons';
import { reportApi, eventApi, expenseFormApi } from '../services/api';
import dayjs from 'dayjs';

const { Title, Text } = Typography;

const Alerts = () => {
  const [loading, setLoading] = useState(false);
  const [alerts, setAlerts] = useState({
    lowCheckInEvents: [],
    pendingExpenseForms: [],
    overBudgetExpenseForms: []
  });
  const [taskResults, setTaskResults] = useState([]);
  const [events, setEvents] = useState([]);

  const fetchData = async () => {
    setLoading(true);
    try {
      const [alertsRes, tasksRes, eventsRes] = await Promise.all([
        reportApi.getAlerts(),
        reportApi.getTaskResults(),
        eventApi.getAll()
      ]);
      
      setAlerts(alertsRes.data);
      setTaskResults(tasksRes.data);
      setEvents(eventsRes.data);
    } catch (error) {
      message.error('获取预警数据失败');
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

  const handleApprove = async (id) => {
    try {
      await expenseFormApi.approve(id);
      message.success('审批通过');
      fetchData();
    } catch (error) {
      message.error('操作失败');
      console.error(error);
    }
  };

  const handleReject = async (id) => {
    try {
      await expenseFormApi.reject(id, '复核不通过');
      message.success('已拒绝');
      fetchData();
    } catch (error) {
      message.error('操作失败');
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

  const totalAlerts = (alerts.lowCheckInEvents?.length || 0) + 
                      (alerts.pendingExpenseForms?.length || 0) + 
                      (alerts.overBudgetExpenseForms?.length || 0);

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>系统预警</h2>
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
            刷新
          </Button>
        </Space>
      </div>

      {totalAlerts > 0 ? (
        <Alert
          message={`当前存在 ${totalAlerts} 个预警项需要处理`}
          type="warning"
          showIcon
          icon={<WarningOutlined />}
          style={{ marginBottom: 16 }}
        />
      ) : (
        <Alert
          message="系统运行正常，无预警项"
          type="success"
          showIcon
          icon={<CheckCircleOutlined />}
          style={{ marginBottom: 16 }}
        />
      )}

      <Row gutter={[16, 16]} style={{ marginBottom: 16 }}>
        <Col xs={12} sm={8}>
          <Card size="small">
            <Statistic
              title="低签到率活动"
              value={alerts.lowCheckInEvents?.length || 0}
              valueStyle={{ color: '#faad14' }}
              prefix={<CalendarOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card size="small">
            <Statistic
              title="待审核费用单"
              value={alerts.pendingExpenseForms?.length || 0}
              valueStyle={{ color: '#1890ff' }}
              prefix={<FileTextOutlined />}
            />
          </Card>
        </Col>
        <Col xs={12} sm={8}>
          <Card size="small">
            <Statistic
              title="超预算费用单"
              value={alerts.overBudgetExpenseForms?.length || 0}
              valueStyle={{ color: '#ff4d4f' }}
              prefix={<ExclamationCircleOutlined />}
            />
          </Card>
        </Col>
      </Row>

      <Divider>低签到率活动预警</Divider>
      
      {alerts.lowCheckInEvents && alerts.lowCheckInEvents.length > 0 ? (
        <List
          size="small"
          bordered
          dataSource={alerts.lowCheckInEvents}
          renderItem={event => (
            <List.Item>
              <List.Item.Meta
                avatar={<WarningOutlined style={{ color: '#faad14', fontSize: 24 }} />}
                title={
                  <Space>
                    <Text strong>{event.theme}</Text>
                    {getStatusTag(event.status)}
                  </Space>
                }
                description={
                  <Space>
                    <Text>预计人数: {event.expectedParticipants}</Text>
                    <Text>已报名: {event.registeredParticipants}</Text>
                    <Text type="secondary">签到率低于50%</Text>
                  </Space>
                }
              />
              <Tag color="orange">需要关注</Tag>
            </List.Item>
          )}
        />
      ) : (
        <Card size="small">
          <Text type="secondary">暂无低签到率活动预警</Text>
        </Card>
      )}

      <Divider>待审核费用单预警</Divider>
      
      {alerts.pendingExpenseForms && alerts.pendingExpenseForms.length > 0 ? (
        <List
          size="small"
          bordered
          dataSource={alerts.pendingExpenseForms}
          renderItem={form => {
            const event = events.find(e => e.id === form.eventId);
            return (
              <List.Item
                actions={[
                  <Button 
                    type="link" 
                    size="small" 
                    icon={<CheckCircleOutlined />}
                    onClick={() => handleApprove(form.id)}
                  >
                    通过
                  </Button>,
                  <Button 
                    type="link" 
                    size="small" 
                    danger
                    icon={<ExclamationCircleOutlined />}
                    onClick={() => handleReject(form.id)}
                  >
                    拒绝
                  </Button>
                ]}
              >
                <List.Item.Meta
                  avatar={<FileTextOutlined style={{ color: '#1890ff', fontSize: 24 }} />}
                  title={
                    <Space>
                      <Text strong>{form.formNo}</Text>
                      <Tag color="blue">待审核</Tag>
                    </Space>
                  }
                  description={
                    <Space>
                      <Text>活动: {event?.theme || form.eventId}</Text>
                      <Text>申请金额: ¥{form.claimedAmount?.toLocaleString() || 0}</Text>
                      {form.reviewComment && <Text type="secondary">{form.reviewComment}</Text>}
                    </Space>
                  }
                />
              </List.Item>
            );
          }}
        />
      ) : (
        <Card size="small">
          <Text type="secondary">暂无待审核费用单预警</Text>
        </Card>
      )}

      <Divider>超预算费用单预警（需复核）</Divider>
      
      {alerts.overBudgetExpenseForms && alerts.overBudgetExpenseForms.length > 0 ? (
        <List
          size="small"
          bordered
          dataSource={alerts.overBudgetExpenseForms}
          renderItem={form => {
            const event = events.find(e => e.id === form.eventId);
            return (
              <List.Item
                actions={[
                  <Button 
                    type="link" 
                    size="small" 
                    icon={<CheckCircleOutlined />}
                    onClick={() => handleApprove(form.id)}
                  >
                    复核通过
                  </Button>,
                  <Button 
                    type="link" 
                    size="small" 
                    danger
                    icon={<ExclamationCircleOutlined />}
                    onClick={() => handleReject(form.id)}
                  >
                    驳回
                  </Button>
                ]}
              >
                <List.Item.Meta
                  avatar={<ExclamationCircleOutlined style={{ color: '#ff4d4f', fontSize: 24 }} />}
                  title={
                    <Space>
                      <Text strong>{form.formNo}</Text>
                      <Tag color="red">超预算</Tag>
                    </Space>
                  }
                  description={
                    <Space direction="vertical" size={4}>
                      <Text>活动: {event?.theme || form.eventId}</Text>
                      <Space>
                        <Text type="danger">申请金额: ¥{form.claimedAmount?.toLocaleString() || 0}</Text>
                        <Text type="secondary">活动预算: ¥{event?.totalBudget?.toLocaleString() || 0}</Text>
                      </Space>
                      {form.reviewComment && <Text type="warning">{form.reviewComment}</Text>}
                    </Space>
                  }
                />
              </List.Item>
            );
          }}
        />
      ) : (
        <Card size="small">
          <Text type="secondary">暂无超预算费用单预警</Text>
        </Card>
      )}

      <Divider>最近定时任务执行记录</Divider>
      
      {taskResults && taskResults.length > 0 ? (
        <List
          size="small"
          bordered
          dataSource={taskResults.slice(-10).reverse()}
          renderItem={item => (
            <List.Item>
              <List.Item.Meta
                title={item.taskName}
                description={`执行时间: ${item.executeTime ? dayjs(item.executeTime).format('YYYY-MM-DD HH:mm:ss') : '-'}`}
              />
              <Space>
                <Tag color={item.affectedCount > 0 ? 'orange' : 'default'}>
                  {item.result}
                </Tag>
                <Text type="secondary">影响数量: {item.affectedCount}</Text>
              </Space>
            </List.Item>
          )}
        />
      ) : (
        <Card size="small">
          <Text type="secondary">暂无定时任务执行记录</Text>
        </Card>
      )}
    </div>
  );
};

export default Alerts;
