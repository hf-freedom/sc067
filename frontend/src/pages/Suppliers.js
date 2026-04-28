import React, { useState, useEffect } from 'react';
import { 
  Table, 
  Button, 
  Modal, 
  Form, 
  Input, 
  InputNumber, 
  Select, 
  message, 
  Space, 
  Popconfirm, 
  Tag,
  Rate
} from 'antd';
import { 
  PlusOutlined, 
  EditOutlined, 
  DeleteOutlined,
  ReloadOutlined
} from '@ant-design/icons';
import { supplierApi, eventApi } from '../services/api';

const { Option } = Select;

const Suppliers = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [events, setEvents] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [currentItem, setCurrentItem] = useState(null);
  const [form] = Form.useForm();

  const fetchData = async () => {
    setLoading(true);
    try {
      const [suppliersRes, eventsRes] = await Promise.all([
        supplierApi.getAll(),
        eventApi.getAll()
      ]);
      setData(suppliersRes.data);
      setEvents(eventsRes.data);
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
      'PENDING': { color: 'orange', text: '待确认' },
      'APPROVED': { color: 'green', text: '已审批' },
      'IN_SERVICE': { color: 'blue', text: '服务中' },
      'COMPLETED': { color: 'purple', text: '已完成' },
      'CANCELLED': { color: 'default', text: '已取消' },
      'BREACH': { color: 'red', text: '违约' }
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
      await supplierApi.delete(id);
      message.success('删除成功');
      fetchData();
    } catch (error) {
      message.error('删除失败');
      console.error(error);
    }
  };

  const handleSubmit = async (values) => {
    try {
      if (currentItem) {
        await supplierApi.update(currentItem.id, values);
        message.success('更新成功');
      } else {
        await supplierApi.create(values);
        message.success('创建成功');
      }
      
      setModalVisible(false);
      fetchData();
    } catch (error) {
      message.error(currentItem ? '更新失败' : '创建失败');
      console.error(error);
    }
  };

  const handleUpdateRating = async (id, rating) => {
    try {
      await supplierApi.updateRating(id, rating);
      message.success('评分更新成功');
      fetchData();
    } catch (error) {
      message.error('评分更新失败');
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
      title: '供应商名称',
      dataIndex: 'name',
      key: 'name',
    },
    {
      title: '服务类型',
      dataIndex: 'serviceType',
      key: 'serviceType',
      render: (type) => getServiceTypeTag(type),
      width: 100,
    },
    {
      title: '报价',
      dataIndex: 'quotedPrice',
      key: 'quotedPrice',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
      width: 120,
    },
    {
      title: '实际价格',
      dataIndex: 'actualPrice',
      key: 'actualPrice',
      render: (val) => val ? `¥${val.toLocaleString()}` : '-',
      width: 120,
    },
    {
      title: '评分',
      dataIndex: 'rating',
      key: 'rating',
      width: 120,
      render: (rating, record) => (
        <Rate 
          disabled={record.status === 'COMPLETED' || record.status === 'APPROVED'}
          value={rating || 0}
          onChange={(value) => handleUpdateRating(record.id, value)}
        />
      ),
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => getStatusTag(status),
      width: 100,
    },
    {
      title: '联系人',
      dataIndex: 'contactPerson',
      key: 'contactPerson',
      width: 100,
    },
    {
      title: '联系电话',
      dataIndex: 'contactPhone',
      key: 'contactPhone',
      width: 120,
    },
    {
      title: '关联活动',
      dataIndex: 'eventId',
      key: 'eventId',
      width: 200,
      render: (eventId) => {
        const event = events.find(e => e.id === eventId);
        return event ? event.theme : '-';
      },
    },
    {
      title: '操作',
      key: 'action',
      width: 180,
      render: (_, record) => (
        <Space size="small">
          <Button 
            type="link" 
            size="small" 
            icon={<EditOutlined />} 
            onClick={() => handleEdit(record)}
          >
            编辑
          </Button>
          {['PENDING', 'CANCELLED'].includes(record.status) && (
            <Popconfirm
              title="确认删除该供应商？"
              onConfirm={() => handleDelete(record.id)}
              okText="确认"
              cancelText="取消"
            >
              <Button 
                type="link" 
                size="small" 
                danger
                icon={<DeleteOutlined />}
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
        <h2 style={{ margin: 0 }}>供应商管理</h2>
        <Space>
          <Button 
            icon={<ReloadOutlined />} 
            onClick={fetchData}
            loading={loading}
          >
            刷新
          </Button>
          <Button 
            type="primary" 
            icon={<PlusOutlined />} 
            onClick={handleCreate}
          >
            新建供应商
          </Button>
        </Space>
      </div>

      <Table
        columns={columns}
        dataSource={data}
        rowKey="id"
        loading={loading}
        scroll={{ x: 1400 }}
      />

      <Modal
        title={currentItem ? '编辑供应商' : '新建供应商'}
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
            name="name"
            label="供应商名称"
            rules={[{ required: true, message: '请输入供应商名称' }]}
          >
            <Input placeholder="请输入供应商名称" />
          </Form.Item>

          <Form.Item
            name="serviceType"
            label="服务类型"
            rules={[{ required: true, message: '请选择服务类型' }]}
          >
            <Select placeholder="请选择服务类型">
              <Option value="CATERING">餐饮</Option>
              <Option value="VENUE">场地</Option>
              <Option value="GIFT">礼品</Option>
              <Option value="EQUIPMENT">设备</Option>
            </Select>
          </Form.Item>

          <Form.Item
            name="quotedPrice"
            label="报价金额"
            rules={[{ required: true, message: '请输入报价金额' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入报价金额"
              min={0}
              precision={2}
              prefix="¥"
            />
          </Form.Item>

          <Form.Item
            name="eventId"
            label="关联活动"
            rules={[{ required: true, message: '请选择关联活动' }]}
          >
            <Select placeholder="请选择关联活动">
              {events.map(event => (
                <Option key={event.id} value={event.id}>
                  {event.theme}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="contactPerson"
            label="联系人"
          >
            <Input placeholder="请输入联系人姓名" />
          </Form.Item>

          <Form.Item
            name="contactPhone"
            label="联系电话"
          >
            <Input placeholder="请输入联系电话" />
          </Form.Item>

          <Form.Item>
            <Space>
              <Button type="primary" htmlType="submit">
                {currentItem ? '更新' : '创建'}
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>
    </div>
  );
};

export default Suppliers;
