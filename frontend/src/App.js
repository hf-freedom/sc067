import React, { useState } from 'react';
import { Layout, Menu } from 'antd';
import { 
  DashboardOutlined, 
  CalendarOutlined, 
  TeamOutlined, 
  ShoppingOutlined, 
  CheckCircleOutlined, 
  FileTextOutlined, 
  BarChartOutlined,
  BellOutlined,
  SettingOutlined
} from '@ant-design/icons';
import { Routes, Route, useNavigate, useLocation } from 'react-router-dom';
import Dashboard from './pages/Dashboard';
import Events from './pages/Events';
import Suppliers from './pages/Suppliers';
import Materials from './pages/Materials';
import Participants from './pages/Participants';
import ExpenseForms from './pages/ExpenseForms';
import Reports from './pages/Reports';
import Alerts from './pages/Alerts';

const { Sider, Content } = Layout;

function App() {
  const [collapsed, setCollapsed] = useState(false);
  const navigate = useNavigate();
  const location = useLocation();

  const menuItems = [
    { key: '/', icon: <DashboardOutlined />, label: '仪表盘' },
    { key: '/events', icon: <CalendarOutlined />, label: '活动管理' },
    { key: '/suppliers', icon: <TeamOutlined />, label: '供应商管理' },
    { key: '/materials', icon: <ShoppingOutlined />, label: '物料管理' },
    { key: '/participants', icon: <CheckCircleOutlined />, label: '签到管理' },
    { key: '/expense-forms', icon: <FileTextOutlined />, label: '费用核销' },
    { key: '/reports', icon: <BarChartOutlined />, label: '报表分析' },
    { key: '/alerts', icon: <BellOutlined />, label: '系统预警' },
  ];

  const handleMenuClick = (e) => {
    navigate(e.key);
  };

  const getSelectedKey = () => {
    const path = location.pathname;
    if (path === '/') return '/';
    const matchedItem = menuItems.find(item => path.startsWith(item.key));
    return matchedItem ? matchedItem.key : '/';
  };

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider collapsible collapsed={collapsed} onCollapse={(value) => setCollapsed(value)}>
        <div className="logo">
          {collapsed ? 'EM' : '活动管理系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[getSelectedKey()]}
          items={menuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Content style={{ margin: '16px' }}>
          <div style={{ padding: 24, minHeight: 360, background: '#fff' }}>
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/events" element={<Events />} />
              <Route path="/suppliers" element={<Suppliers />} />
              <Route path="/materials" element={<Materials />} />
              <Route path="/participants" element={<Participants />} />
              <Route path="/expense-forms" element={<ExpenseForms />} />
              <Route path="/reports" element={<Reports />} />
              <Route path="/alerts" element={<Alerts />} />
            </Routes>
          </div>
        </Content>
      </Layout>
    </Layout>
  );
}

export default App;
