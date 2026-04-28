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
  Card,
  Descriptions,
  Divider,
  List,
  Typography,
  Row,
  Col,
  Statistic
} from 'antd';
import { 
  PlusOutlined, 
  CheckCircleOutlined, 
  CloseCircleOutlined,
  ReloadOutlined,
  EyeOutlined,
  DollarOutlined,
  WarningOutlined
} from '@ant-design/icons';
import { expenseFormApi, eventApi, supplierApi } from '../services/api';
import dayjs from 'dayjs';

const { Option } = Select;
const { TextArea } = Input;
const { Title, Text } = Typography;

const ExpenseForms = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [events, setEvents] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [currentItem, setCurrentItem] = useState(null);
  const [selectedItem, setSelectedItem] = useState(null);
  const [items, setItems] = useState([{ name: '', amount: 0, description: '' }]);
  const [form] = Form.useForm();

  const fetchData = async () => {
    setLoading(true);
    try {
      const [expenseRes, eventsRes, suppliersRes] = await Promise.all([
        expenseFormApi.getAll(),
        eventApi.getAll(),
        supplierApi.getAll()
      ]);
      
      setData(expenseRes.data);
      setEvents(eventsRes.data);
      setSuppliers(suppliersRes.data);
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
      'DRAFT': { color: 'default', text: '草稿' },
      'SUBMITTED': { color: 'blue', text: '已提交' },
      'PENDING_REVIEW': { color: 'orange', text: '待审核' },
      'OVER_BUDGET': { color: 'red', text: '超预算' },
      'REVIEWING': { color: 'purple', text: '复核中' },
      'APPROVED': { color: 'green', text: '已通过' },
      'REJECTED': { color: 'red', text: '已拒绝' },
      'PAID': { color: 'green', text: '已付款' }
    };
    const s = statusMap[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const handleCreate = () => {
    setCurrentItem(null);
    setItems([{ name: '', amount: 0, description: '' }]);
    form.resetFields();
    setModalVisible(true);
  };

  const handleView = async (record) => {
    setSelectedItem(record);
    setDetailModalVisible(true);
  };

  const handleSubmit = async (values) => {
    try {
      const totalClaimed = items.reduce((sum, item) => sum + (item.amount || 0), 0);
      
      const payload = {
        ...values,
        items: items.filter(item => item.name && item.amount > 0),
        claimedAmount: totalClaimed
      };
      
      await expenseFormApi.create(payload);
      message.success('创建成功');
      
      setModalVisible(false);
      fetchData();
    } catch (error) {
      message.error('创建失败');
      console.error(error);
    }
  };

  const handleSubmitForm = async (id) => {
    try {
      await expenseFormApi.submit(id);
      message.success('提交成功');
      fetchData();
    } catch (error) {
      message.error('提交失败');
      console.error(error);
    }
  };

  const handleApprove = async (id) => {
    Modal.confirm({
      title: '确认审批通过',
      content: '审批通过后，该费用单将进入付款流程。',
      okText: '确认',
      okType: 'primary',
      cancelText: '取消',
      onOk: async () => {
        try {
          await expenseFormApi.approve(id);
          message.success('审批通过');
          fetchData();
        } catch (error) {
          message.error('操作失败');
          console.error(error);
        }
      },
    });
  };

  const handleReject = async (id) => {
    Modal.confirm({
      title: '拒绝审批',
      content: '请输入拒绝原因：',
      okText: '确认拒绝',
      okType: 'danger',
      cancelText: '取消',
      onOk: async () => {
        try {
          await expenseFormApi.reject(id, '审核不通过');
          message.success('已拒绝');
          fetchData();
        } catch (error) {
          message.error('操作失败');
          console.error(error);
        }
      },
    });
  };

  const handlePay = async (id) => {
    Modal.confirm({
      title: '确认付款',
      content: '确认已完成付款吗？',
      okText: '确认',
      okType: 'primary',
      cancelText: '取消',
      onOk: async () => {
        try {
          await expenseFormApi.pay(id);
          message.success('付款完成');
          fetchData();
        } catch (error) {
          message.error('操作失败');
          console.error(error);
        }
      },
    });
  };

  const addItem = () => {
    setItems([...items, { name: '', amount: 0, description: '' }]);
  };

  const removeItem = (index) => {
    const newItems = [...items];
    newItems.splice(index, 1);
    setItems(newItems);
  };

  const updateItem = (index, field, value) => {
    const newItems = [...items];
    newItems[index][field] = value;
    setItems(newItems);
  };

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
    {
      title: '费用单号',
      dataIndex: 'formNo',
      key: 'formNo',
      width: 180,
    },
    {
      title: '状态',
      dataIndex: 'status',
      key: 'status',
      render: (status) => (
        <Space>
          {getStatusTag(status)}
          {status === 'OVER_BUDGET' && <WarningOutlined style={{ color: '#ff4d4f' }} />}
        </Space>
      ),
      width: 120,
    },
    {
      title: '报价金额',
      dataIndex: 'quotedAmount',
      key: 'quotedAmount',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
      width: 120,
    },
    {
      title: '申请金额',
      dataIndex: 'claimedAmount',
      key: 'claimedAmount',
      render: (val, record) => (
        <Space>
          <Text strong>{`¥${val?.toLocaleString() || 0}`}</Text>
          {record.quotedAmount && val > record.quotedAmount && (
            <Tag color="red">超报价</Tag>
          )}
        </Space>
      ),
      width: 120,
    },
    {
      title: '审批金额',
      dataIndex: 'approvedAmount',
      key: 'approvedAmount',
      render: (val) => val ? `¥${val.toLocaleString()}` : '-',
      width: 120,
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
      title: '供应商',
      dataIndex: 'supplierId',
      key: 'supplierId',
      width: 150,
      render: (supplierId) => {
        const supplier = suppliers.find(s => s.id === supplierId);
        return supplier ? supplier.name : '-';
      },
    },
    {
      title: '提交时间',
      dataIndex: 'submittedAt',
      key: 'submittedAt',
      render: (val) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
      width: 160,
    },
    {
      title: '操作',
      key: 'action',
      width: 250,
      render: (_, record) => (
        <Space size="small" wrap>
          <Button 
            type="link" 
            size="small" 
            icon={<EyeOutlined />}
            onClick={() => handleView(record)}
          >
            详情
          </Button>
          
          {record.status === 'DRAFT' && (
            <Button 
              type="link" 
              size="small" 
              onClick={() => handleSubmitForm(record.id)}
            >
              提交
            </Button>
          )}
          
          {['PENDING_REVIEW', 'OVER_BUDGET', 'REVIEWING'].includes(record.status) && (
            <>
              <Button 
                type="link" 
                size="small" 
                icon={<CheckCircleOutlined />}
                onClick={() => handleApprove(record.id)}
              >
                通过
              </Button>
              <Button 
                type="link" 
                size="small" 
                danger
                icon={<CloseCircleOutlined />}
                onClick={() => handleReject(record.id)}
              >
                拒绝
              </Button>
            </>
          )}
          
          {record.status === 'APPROVED' && (
            <Button 
              type="link" 
              size="small" 
              icon={<DollarOutlined />}
              onClick={() => handlePay(record.id)}
            >
              付款
            </Button>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>费用核销</h2>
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
            新建费用单
          </Button>
        </Space>
      </div>

      <Table
        columns={columns}
        dataSource={data}
        rowKey="id"
        loading={loading}
        scroll={{ x: 1600 }}
      />

      <Modal
        title="新建费用单"
        open={modalVisible}
        onCancel={() => setModalVisible(false)}
        footer={null}
        width={700}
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
              {events.filter(e => e.status === 'COMPLETED').map(event => (
                <Option key={event.id} value={event.id}>
                  {event.theme}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Form.Item
            name="supplierId"
            label="供应商"
            rules={[{ required: true, message: '请选择供应商' }]}
          >
            <Select placeholder="请选择供应商" showSearch optionFilterProp="children">
              {suppliers.map(supplier => (
                <Option key={supplier.id} value={supplier.id}>
                  {supplier.name}
                </Option>
              ))}
            </Select>
          </Form.Item>

          <Divider>费用明细</Divider>
          
          {items.map((item, index) => (
            <Card size="small" style={{ marginBottom: 12 }} key={index}>
              <Row gutter={16}>
                <Col span={8}>
                  <Form.Item label="费用项目" style={{ marginBottom: 0 }}>
                    <Input
                      value={item.name}
                      onChange={(e) => updateItem(index, 'name', e.target.value)}
                      placeholder="请输入费用项目"
                    />
                  </Form.Item>
                </Col>
                <Col span={6}>
                  <Form.Item label="金额" style={{ marginBottom: 0 }}>
                    <InputNumber
                      style={{ width: '100%' }}
                      value={item.amount}
                      onChange={(value) => updateItem(index, 'amount', value)}
                      min={0}
                      precision={2}
                      prefix="¥"
                      placeholder="金额"
                    />
                  </Form.Item>
                </Col>
                <Col span={8}>
                  <Form.Item label="描述" style={{ marginBottom: 0 }}>
                    <Input
                      value={item.description}
                      onChange={(e) => updateItem(index, 'description', e.target.value)}
                      placeholder="描述"
                    />
                  </Form.Item>
                </Col>
                <Col span={2}>
                  <Form.Item label=" " style={{ marginBottom: 0 }}>
                    {items.length > 1 && (
                      <Button danger onClick={() => removeItem(index)}>删除</Button>
                    )}
                  </Form.Item>
                </Col>
              </Row>
            </Card>
          ))}
          
          <Button type="dashed" onClick={addItem} block>
            <PlusOutlined /> 添加费用项目
          </Button>

          <Card style={{ marginTop: 16 }}>
            <Statistic
              title="申请总金额"
              value={items.reduce((sum, item) => sum + (item.amount || 0), 0)}
              prefix="¥"
              valueStyle={{ color: '#1890ff' }}
            />
          </Card>

          <Form.Item
            name="remark"
            label="备注"
            style={{ marginTop: 16 }}
          >
            <TextArea placeholder="请输入备注信息" rows={3} />
          </Form.Item>

          <Form.Item style={{ marginTop: 16 }}>
            <Space>
              <Button type="primary" htmlType="submit">
                创建
              </Button>
              <Button onClick={() => setModalVisible(false)}>取消</Button>
            </Space>
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title="费用单详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={700}
      >
        {selectedItem && (
          <div>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="费用单号">{selectedItem.formNo}</Descriptions.Item>
              <Descriptions.Item label="状态">{getStatusTag(selectedItem.status)}</Descriptions.Item>
              <Descriptions.Item label="报价金额">¥{selectedItem.quotedAmount?.toLocaleString() || 0}</Descriptions.Item>
              <Descriptions.Item label="申请金额">¥{selectedItem.claimedAmount?.toLocaleString() || 0}</Descriptions.Item>
              <Descriptions.Item label="审批金额">
                {selectedItem.approvedAmount ? `¥${selectedItem.approvedAmount.toLocaleString()}` : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="提交时间">
                {selectedItem.submittedAt ? dayjs(selectedItem.submittedAt).format('YYYY-MM-DD HH:mm') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="关联活动" span={2}>
                {events.find(e => e.id === selectedItem.eventId)?.theme || '-'}
              </Descriptions.Item>
              <Descriptions.Item label="供应商" span={2}>
                {suppliers.find(s => s.id === selectedItem.supplierId)?.name || '-'}
              </Descriptions.Item>
              {selectedItem.reviewComment && (
                <Descriptions.Item label="审核意见" span={2}>
                  {selectedItem.reviewComment}
                </Descriptions.Item>
              )}
            </Descriptions>

            {selectedItem.items && selectedItem.items.length > 0 && (
              <>
                <Divider>费用明细</Divider>
                <List
                  size="small"
                  bordered
                  dataSource={selectedItem.items}
                  renderItem={item => (
                    <List.Item>
                      <List.Item.Meta
                        title={item.name}
                        description={item.description}
                      />
                      <Text strong>¥{item.amount?.toLocaleString() || 0}</Text>
                    </List.Item>
                  )}
                />
              </>
            )}
          </div>
        )}
      </Modal>
    </div>
  );
};

export default ExpenseForms;
