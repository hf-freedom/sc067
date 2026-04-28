import React, { useState, useEffect } from 'react';
import { 
  Table, 
  Button, 
  Modal, 
  Form, 
  Input, 
  Select, 
  message, 
  Space, 
  Popconfirm, 
  Tag,
  Card,
  Statistic,
  Row,
  Col
} from 'antd';
import { 
  PlusOutlined, 
  CheckCircleOutlined, 
  CloseCircleOutlined,
  ReloadOutlined,
  UserOutlined,
  LoginOutlined
} from '@ant-design/icons';
import { participantApi, eventApi } from '../services/api';
import dayjs from 'dayjs';

const { Option } = Select;

const Participants = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [events, setEvents] = useState([]);
  const [stats, setStats] = useState({ total: 0, checkedIn: 0, registered: 0 });
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [eventStats, setEventStats] = useState(null);
  const [modalVisible, setModalVisible] = useState(false);
  const [currentItem, setCurrentItem] = useState(null);
  const [form] = Form.useForm();

  const fetchData = async (eventId = null) => {
    setLoading(true);
    try {
      const [participantsRes, eventsRes] = await Promise.all([
        eventId ? participantApi.getByEventId(eventId) : participantApi.getAll(),
        eventApi.getAll()
      ]);
      
      setData(participantsRes.data);
      setEvents(eventsRes.data);
      
      const checkedIn = participantsRes.data.filter(p => p.checkedIn).length;
      const registered = participantsRes.data.filter(p => p.status === 'REGISTERED').length;
      
      setStats({
        total: participantsRes.data.length,
        checkedIn,
        registered
      });

      if (eventId) {
        try {
          const statsRes = await participantApi.getStats(eventId);
          setEventStats(statsRes.data);
        } catch (e) {
          console.error('获取活动统计失败', e);
        }
      } else {
        setEventStats(null);
      }
    } catch (error) {
      message.error('获取数据失败');
      console.error(error);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const getStatusTag = (status) => {
    const statusMap = {
      'REGISTERED': { color: 'blue', text: '已报名' },
      'CHECKED_IN': { color: 'green', text: '已签到' },
      'CANCELLED': { color: 'default', text: '已取消' }
    };
    const s = statusMap[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const getCheckInTag = (isCheckedIn) => {
    if (isCheckedIn) {
      return <Tag color="green" icon={<CheckCircleOutlined />}>已签到</Tag>;
    }
    return <Tag color="orange" icon={<CloseCircleOutlined />}>未签到</Tag>;
  };

  const handleEventChange = (eventId) => {
    setSelectedEvent(eventId);
    fetchData(eventId);
  };

  const handleCreate = () => {
    setCurrentItem(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setCurrentItem(record);
    form.setFieldsValue(record);
    setModalVisible(true);
  };

  const handleDelete = async (id) => {
    try {
      await participantApi.delete(id);
      message.success('删除成功');
      fetchData(selectedEvent);
    } catch (error) {
      message.error('删除失败');
      console.error(error);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (currentItem) {
        await participantApi.update(currentItem.id, values);
        message.success('更新成功');
      } else {
        await participantApi.register(values);
        message.success('报名成功');
      }
      
      setModalVisible(false);
      fetchData(selectedEvent);
    } catch (error) {
      message.error(currentItem ? '更新失败' : '报名失败');
      console.error(error);
    }
  };

  const handleCheckIn = async (id) => {
    try {
      await participantApi.checkIn(id, 'manual');
      message.success('签到成功');
      fetchData(selectedEvent);
    } catch (error) {
      message.error('签到失败');
      console.error(error);
    }
  };

  const handleCancelRegistration = async (id) => {
    try {
      await participantApi.cancel(id);
      message.success('取消报名成功');
      fetchData(selectedEvent);
    } catch (error) {
      message.error('取消报名失败');
      console.error(error);
    }
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
    {
      title: '姓名',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '电话',
      dataIndex: 'phone',
      key: 'phone',
      width: 120,
    },
    {
      title: '邮箱',
      dataIndex: 'email',
      key: 'email',
      ellipsis: true,
      width: 180,
    },
    {
      title: '公司',
      dataIndex: 'company',
      key: 'company',
      ellipsis: true,
      width: 150,
    },
    {
      title: '职位',
      dataIndex: 'position',
      key: 'position',
      width: 100,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => getStatusTag(status),
      width: 100,
    },
    {
      title: '签到状态',
      dataIndex: 'checkedIn',
      key: 'checkedIn',
      render: (checkedIn) => getCheckInTag(checkedIn),
      width: 100,
    },
    {
      title: '签到时间',
      dataIndex: 'checkInTime',
      key: 'checkInTime',
      render: (val) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
      width: 160,
    },
    {
      title: '签到方式',
      dataIndex: 'checkInMethod',
      key: 'checkInMethod',
      render: (val) => val === 'manual' ? '手动签到' : val,
      width: 100,
    },
    {
      title: '关联活动',
      dataIndex: 'eventId',
      key: 'eventId',
      width: 150,
      render: (eventId) => {
        const event = events.find(e => e.id === eventId);
        return event ? event.theme : '-';
      },
    },
    {
      title: '操作',
      key: 'action',
      width: 200,
      render: (_, record) => (
        <Space size="small" wrap>
          {!record.checkedIn && record.status !== 'CANCELLED' && (
            <Button 
              type="link" 
              size="small" 
              icon={<LoginOutlined />}
              onClick={() => handleCheckIn(record.id)}
            >
              签到
            </Button>
          )}
          
          {record.status === 'REGISTERED' && !record.checkedIn && (
            <Button 
              type="link" 
              size="small" 
              danger
              onClick={() => handleCancelRegistration(record.id)}
            >
              取消报名
            </Button>
          )}
          
          <Button 
            type="link" 
            size="small" 
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          
          {!record.checkedIn && (
            <Popconfirm
              title="确认删除该参会人员？"
              onConfirm={() => handleDelete(record.id)}
              okText="确认"
              cancelText="取消"
            >
              <Button 
                type="link" 
                size="small" 
                danger
              >
                删除
              </Button>
            </Popconfirm>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>签到管理</h2>
        <Space>
          <Select
            placeholder="选择活动筛选"
            style={{ width: 250 }}
            allowClear
            value={selectedEvent}
            onChange={handleEventChange}
            showSearch
            optionFilterProp="children"
          >
            {events.map(event => (
              <Option key={event.id} value={event.id}>
                {event.theme}
              </Option>
            ))}
          </Select>
          <Button 
            icon={<ReloadOutlined />} 
            onClick={() => fetchData(selectedEvent)}
            loading={loading}
          >
            刷新
          </Button>
          <Button 
            type="primary" 
            icon={<PlusOutlined />} 
            onClick={handleCreate}
          >
            新增报名
          </Button>
        </Space>
      </div>

      <Row gutter={16} style={{ marginBottom: 16 }}>
        <Col span={6}>
          <Card size="small">
            <Statistic
              title="总参与人数"
              value={stats.total}
              prefix={<UserOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card size="small">
            <Statistic
              title="已签到"
              value={stats.checkedIn}
              valueStyle={{ color: '#52c41a' }}
              prefix={<CheckCircleOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card size="small">
            <Statistic
              title="未签到"
              value={stats.total - stats.checkedIn}
              valueStyle={{ color: '#faad14' }}
              prefix={<CloseCircleOutlined />}
            />
          </Card>
        </Col>
        <Col span={6}>
          <Card size="small">
            <Statistic
              title="签到率"
              value={stats.total > 0 ? ((stats.checkedIn / stats.total) * 100).toFixed(1) : 0}
              suffix="%"
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>
        </Col>
      </Row>

      {eventStats && (
        <Card size="small" title="活动报名统计" style={{ marginBottom: 16 }}>
          <Row gutter={16}>
            <Col span={8}>
              <Statistic title="已报名人数" value={eventStats.registeredCount} />
            </Col>
            <Col span={8}>
              <Statistic title="已签到人数" value={eventStats.checkInCount} />
            </Col>
            <Col span={8}>
              <Statistic 
                title="剩余名额" 
                value={eventStats.availableSlots}
                valueStyle={{ color: eventStats.availableSlots > 0 ? '#52c41a' : '#ff4d4f' }}
              />
            </Col>
          </Row>
          {eventStats.isEventFull && (
            <div style={{ marginTop: 12, color: '#faad14' }}>
              ⚠️ 该活动名额已满
            </div>
          )}
        </Card>
      )}

      <Table
        columns={columns}
        dataSource={data}
        rowKey="id"
        loading={loading}
        scroll={{ x: 1600 }}
      />

      <Modal
        title={currentItem ? '编辑参会人员' : '新增报名'}
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={600}
      >
        <Form
          form={form}
          layout="vertical"
          onFinish={handleSubmit}
        >
          <Form.Item
            name="eventId"
            label="活动"
            rules={[{ required: true, message: '请选择活动' }]}
          >
            <Select placeholder="请选择活动" showSearch optionFilterProp="children">
              {events.filter(e => ['APPROVED', 'ONGOING'].includes(e.status)).map(event => (
                <Option key={event.id} value={event.id}>
                  {event.theme}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="name"
            label="姓名"
            rules={[{ required: true, message: '请输入姓名' }]}
          >
            <Input placeholder="请输入姓名" />
          </Form.Item>

          <Form.Item
            name="phone"
            label="电话"
            rules={[{ required: true, message: '请输入电话' }]}
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>

          <Form.Item
            name="email"
            label="邮箱"
          >
            <Input placeholder="请输入邮箱" />
          </Form.Item>

          <Form.Item
            name="company"
            label="公司"
          >
            <Input placeholder="请输入公司名称" />
          </Form.Item>

          <Form.Item
            name="position"
            label="职位"
          >
            <Input placeholder="请输入职位" />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                {currentItem ? '更新' : '报名'}
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Participants;
