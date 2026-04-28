import React, { useState, useEffect } from 'react';
import { 
  Table, 
  Button, 
  Modal, 
  Form, 
  Input, 
  InputNumber, 
  DatePicker, 
  Select, 
  message, 
  Space, 
  Popconfirm, 
  Tag,
  Card,
  Descriptions,
  Divider,
  Tabs,
  List,
  Statistic,
  Row,
  Col
} from 'antd';
import { 
  PlusOutlined, 
  EditOutlined, 
  DeleteOutlined, 
  EyeOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  PlayCircleOutlined,
  PauseCircleOutlined,
  ReloadOutlined
} from '@ant-design/icons';
import { eventApi, supplierApi, materialApi, participantApi, serviceOrderApi } from '../services/api';
import dayjs from 'dayjs';

const { RangePicker } = DatePicker;
const { Option } = Select;
const { TabPane } = Tabs;

const Events = () => {
  const [loading, setLoading] = useState(false);
  const [data, setData] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [materials, setMaterials] = useState([]);
  const [participants, setParticipants] = useState([]);
  const [serviceOrders, setServiceOrders] = useState([]);
  const [modalVisible, setModalVisible] = useState(false);
  const [detailModalVisible, setDetailModalVisible] = useState(false);
  const [currentItem, setCurrentItem] = useState(null);
  const [selectedEvent, setSelectedEvent] = useState(null);
  const [estimatedCost, setEstimatedCost] = useState(null);
  const [form] = Form.useForm();

  const fetchData = async () => {
    setLoading(true);
    try {
      const res = await eventApi.getAll();
      setData(res.data);
    } catch (error) {
      message.error('获取活动列表失败');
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
      'PENDING_APPROVAL': { color: 'orange', text: '待审批' },
      'APPROVED': { color: 'green', text: '已审批' },
      'ONGOING': { color: 'blue', text: '进行中' },
      'COMPLETED': { color: 'purple', text: '已完成' },
      'CANCELLED': { color: 'red', text: '已取消' }
    };
    const s = statusMap[status] || { color: 'default', text: status };
    return <Tag color={s.color}>{s.text}</Tag>;
  };

  const handleCreate = () => {
    setCurrentItem(null);
    form.resetFields();
    setModalVisible(true);
  };

  const handleEdit = (record) => {
    setCurrentItem(record);
    form.setFieldsValue({
      ...record,
      startTime: record.startTime ? dayjs(record.startTime) : null,
      endTime: record.endTime ? dayjs(record.endTime) : null,
    });
    setModalVisible(true);
  };

  const handleView = async (record) => {
    setSelectedEvent(record);
    setDetailModalVisible(true);
    
    try {
      const [costRes, suppliersRes, materialsRes, participantsRes, serviceOrdersRes] = await Promise.all([
        eventApi.getEstimatedCost(record.id),
        supplierApi.getByEventId(record.id),
        materialApi.getByEventId(record.id),
        participantApi.getByEventId(record.id),
        serviceOrderApi.getByEventId(record.id)
      ]);
      setEstimatedCost(costRes.data);
      setSuppliers(suppliersRes.data);
      setMaterials(materialsRes.data);
      setParticipants(participantsRes.data);
      setServiceOrders(serviceOrdersRes.data);
    } catch (error) {
      console.error('获取详情失败', error);
    }
  };

  const handleDelete = async (id) => {
    try {
      await eventApi.delete(id);
      message.success('删除成功');
      fetchData();
    } catch (error) {
      message.error('删除失败');
      console.error(error);
    }
  };

  const handleSubmit = async (values) => {
    try {
      const payload = {
        ...values,
        startTime: values.startTime?.toISOString(),
        endTime: values.endTime?.toISOString(),
      };
      
      if (currentItem) {
        await eventApi.update(currentItem.id, payload);
        message.success('更新成功');
      } else {
        await eventApi.create(payload);
        message.success('创建成功');
      }
      
      setModalVisible(false);
      fetchData();
    } catch (error) {
      message.error(currentItem ? '更新失败' : '创建失败');
      console.error(error);
    }
  };

  const handleApprove = async (id) => {
    try {
      await eventApi.approve(id);
      message.success('审批通过');
      fetchData();
    } catch (error) {
      message.error('审批失败');
      console.error(error);
    }
  };

  const handleReject = async (id) => {
    try {
      await eventApi.reject(id);
      message.success('已退回');
      fetchData();
    } catch (error) {
      message.error('操作失败');
      console.error(error);
    }
  };

  const handleSubmitApproval = async (id) => {
    try {
      await eventApi.submit(id);
      message.success('已提交审批');
      fetchData();
    } catch (error) {
      message.error('提交失败');
      console.error(error);
    }
  };

  const handleStart = async (id) => {
    try {
      await eventApi.start(id);
      message.success('活动已开始');
      fetchData();
    } catch (error) {
      message.error('操作失败');
      console.error(error);
    }
  };

  const handleComplete = async (id) => {
    try {
      await eventApi.complete(id);
      message.success('活动已完成');
      fetchData();
    } catch (error) {
      message.error('操作失败');
      console.error(error);
    }
  };

  const handleCancel = async (id) => {
    Modal.confirm({
      title: '确认取消活动',
      content: '取消活动将释放预算并可能产生供应商违约费用。请输入违约金额：',
      okText: '确认取消',
      okType: 'danger',
      cancelText: '返回',
      onOk: async () => {
        try {
          await eventApi.cancel(id, { breachFee: '0' });
          message.success('活动已取消');
          fetchData();
        } catch (error) {
          message.error('操作失败');
          console.error(error);
        }
      },
    });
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

  const columns = [
    {
      title: 'ID',
      dataIndex: 'id',
      key: 'id',
      width: 80,
    },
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
      width: 100,
    },
    {
      title: '总预算',
      dataIndex: 'totalBudget',
      key: 'totalBudget',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
      width: 120,
    },
    {
      title: '已占用',
      dataIndex: 'occupiedBudget',
      key: 'occupiedBudget',
      render: (val) => `¥${val?.toLocaleString() || 0}`,
      width: 120,
    },
    {
      title: '预计人数',
      dataIndex: 'expectedParticipants',
      key: 'expectedParticipants',
      width: 100,
    },
    {
      title: '已报名',
      dataIndex: 'registeredParticipants',
      key: 'registeredParticipants',
      width: 80,
    },
    {
      title: '开始时间',
      dataIndex: 'startTime',
      key: 'startTime',
      render: (val) => val ? dayjs(val).format('YYYY-MM-DD HH:mm') : '-',
      width: 160,
    },
    {
      title: '操作',
      key: 'action',
      width: 280,
      render: (_, record) => (
        <Space size="small" wrap>
          <Button 
            type="link" 
            size="small" 
            icon={<EyeOutlined />} 
            onClick={() => handleView(record)}
          >
            查看
          </Button>
          
          {record.status === 'DRAFT' && (
            <>
              <Button 
                type="link" 
                size="small" 
                icon={<EditOutlined />} 
                onClick={() => handleEdit(record)}
              >
                编辑
              </Button>
              <Button 
                type="link" 
                size="small" 
                onClick={() => handleSubmitApproval(record.id)}
              >
                提交审批
              </Button>
              <Popconfirm
                title="确认删除该活动？"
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
            </>
          )}
          
          {record.status === 'PENDING_APPROVAL' && (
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
                icon={<CloseCircleOutlined />}
                onClick={() => handleReject(record.id)}
              >
                退回
              </Button>
            </>
          )}
          
          {record.status === 'APPROVED' && (
            <>
              <Button 
                type="link" 
                size="small" 
                icon={<PlayCircleOutlined />}
                onClick={() => handleStart(record.id)}
              >
                开始
              </Button>
              <Button 
                type="link" 
                size="small" 
                danger
                onClick={() => handleCancel(record.id)}
              >
                取消
              </Button>
            </>
          )}
          
          {record.status === 'ONGOING' && (
            <>
              <Button 
                type="link" 
                size="small" 
                icon={<PauseCircleOutlined />}
                onClick={() => handleComplete(record.id)}
              >
                完成
              </Button>
            </>
          )}
        </Space>
      ),
    },
  ];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 16 }}>
        <h2 style={{ margin: 0 }}>活动管理</h2>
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
            新建活动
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
        title={currentItem ? '编辑活动' : '新建活动'}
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
            name="theme"
            label="活动主题"
            rules={[{ required: true, message: '请输入活动主题' }]}
          >
            <Input placeholder="请输入活动主题" />
          </Form.Item>

          <Form.Item
            name="totalBudget"
            label="总预算"
            rules={[{ required: true, message: '请输入总预算' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入总预算"
              min={0}
              precision={2}
              prefix="¥"
            />
          </Form.Item>

          <Form.Item
            name="expectedParticipants"
            label="预计人数"
            rules={[{ required: true, message: '请输入预计人数' }]}
          >
            <InputNumber
              style={{ width: '100%' }}
              placeholder="请输入预计人数"
              min={1}
            />
          </Form.Item>

          <Form.Item
            name="startTime"
            label="开始时间"
            rules={[{ required: true, message: '请选择开始时间' }]}
          >
            <DatePicker
              showTime
              style={{ width: '100%' }}
              placeholder="请选择开始时间"
              format="YYYY-MM-DD HH:mm:ss"
            />
          </Form.Item>

          <Form.Item
            name="endTime"
            label="结束时间"
            rules={[{ required: true, message: '请选择结束时间' }]}
          >
            <DatePicker
              showTime
              style={{ width: '100%' }}
              placeholder="请选择结束时间"
              format="YYYY-MM-DD HH:mm:ss"
            />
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

      <Modal
        title="活动详情"
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        footer={null}
        width={900}
      >
        {selectedEvent && (
          <div>
            <Descriptions bordered column={2} size="small">
              <Descriptions.Item label="活动主题">{selectedEvent.theme}</Descriptions.Item>
              <Descriptions.Item label="状态">{getStatusTag(selectedEvent.status)}</Descriptions.Item>
              <Descriptions.Item label="总预算">¥{selectedEvent.totalBudget?.toLocaleString() || 0}</Descriptions.Item>
              <Descriptions.Item label="已占用预算">¥{selectedEvent.occupiedBudget?.toLocaleString() || 0}</Descriptions.Item>
              <Descriptions.Item label="预计人数">{selectedEvent.expectedParticipants}</Descriptions.Item>
              <Descriptions.Item label="已报名">{selectedEvent.registeredParticipants}</Descriptions.Item>
              <Descriptions.Item label="开始时间">
                {selectedEvent.startTime ? dayjs(selectedEvent.startTime).format('YYYY-MM-DD HH:mm') : '-'}
              </Descriptions.Item>
              <Descriptions.Item label="结束时间">
                {selectedEvent.endTime ? dayjs(selectedEvent.endTime).format('YYYY-MM-DD HH:mm') : '-'}
              </Descriptions.Item>
            </Descriptions>

            {estimatedCost && (
              <Card 
                size="small" 
                title="预算预估" 
                style={{ marginTop: 16 }}
              >
                <Row gutter={16}>
                  <Col span={8}>
                    <Statistic title="预估费用" value={estimatedCost.estimatedCost} prefix="¥" />
                  </Col>
                  <Col span={8}>
                    <Statistic title="总预算" value={estimatedCost.totalBudget} prefix="¥" />
                  </Col>
                  <Col span={8}>
                    <Statistic title="已占用" value={estimatedCost.occupiedBudget} prefix="¥" />
                  </Col>
                </Row>
              </Card>
            )}

            <Divider>关联信息</Divider>

            <Tabs defaultActiveKey="1">
              <TabPane tab={`供应商 (${suppliers.length})`} key="1">
                <List
                  size="small"
                  bordered
                  dataSource={suppliers}
                  renderItem={item => (
                    <List.Item>
                      <List.Item.Meta
                        title={<span>{item.name} {getServiceTypeTag(item.serviceType)}</span>}
                        description={`报价: ¥${item.quotedPrice?.toLocaleString()} | 联系人: ${item.contactPerson}`}
                      />
                      <Tag>{item.status}</Tag>
                    </List.Item>
                  )}
                />
              </TabPane>

              <TabPane tab={`物料 (${materials.length})`} key="2">
                <List
                  size="small"
                  bordered
                  dataSource={materials}
                  renderItem={item => (
                    <List.Item>
                      <List.Item.Meta
                        title={<span>{item.name} {getMaterialTypeTag(item.type)}</span>}
                        description={`单价: ¥${item.unitPrice?.toLocaleString()} | 数量: ${item.quantity} | 总价: ¥${item.totalPrice?.toLocaleString()}`}
                      />
                      <Tag>{item.status}</Tag>
                    </List.Item>
                  )}
                />
              </TabPane>

              <TabPane tab={`报名人员 (${participants.length})`} key="3">
                <List
                  size="small"
                  bordered
                  dataSource={participants}
                  renderItem={item => (
                    <List.Item>
                      <List.Item.Meta
                        title={<span>{item.name}</span>}
                        description={`电话: ${item.phone} | 公司: ${item.company || '-'}`}
                      />
                      <Space>
                        <Tag>{item.status}</Tag>
                        {item.checkedIn ? <Tag color="green">已签到</Tag> : <Tag color="orange">未签到</Tag>}
                      </Space>
                    </List.Item>
                  )}
                />
              </TabPane>

              <TabPane tab={`服务单 (${serviceOrders.length})`} key="4">
                <List
                  size="small"
                  bordered
                  dataSource={serviceOrders}
                  renderItem={item => (
                    <List.Item>
                      <List.Item.Meta
                        title={item.orderNo}
                        description={`报价: ¥${item.quotedPrice?.toLocaleString()} | 服务时间: ${item.serviceStartTime ? dayjs(item.serviceStartTime).format('YYYY-MM-DD') : '-'}`}
                      />
                      <Tag>{item.status}</Tag>
                    </List.Item>
                  )}
                />
              </TabPane>
            </Tabs>
          </div>
        )}
      </Modal>
    </div>
  );
};

export default Events;
