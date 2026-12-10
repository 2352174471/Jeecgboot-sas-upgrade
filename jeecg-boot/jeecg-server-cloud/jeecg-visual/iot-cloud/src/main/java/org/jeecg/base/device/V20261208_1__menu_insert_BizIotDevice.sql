-- 注意：该页面对应的前台目录为views/base文件夹下
-- 如果你想更改到其他目录，请修改sql中component字段对应的值


-- 主菜单
INSERT INTO sys_permission(id, parent_id, name, url, component, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_route, is_leaf, keep_alive, hidden, hide_tab, description, status, del_flag, rule_flag, create_by, create_time, update_by, update_time, internal_or_external)
VALUES ('179673350750601', NULL, '设备信息表', '/base/bizIotDeviceList', 'base/BizIotDeviceList', NULL, NULL, 0, NULL, '1', 0.00, 0, NULL, 1, 0, 0, 0, 0, NULL, '1', 0, 0, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0);

-- 新增
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750602', '179673350750601', '添加设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:add', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 编辑
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750603', '179673350750601', '编辑设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:edit', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 删除
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750604', '179673350750601', '删除设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:delete', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 批量删除
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750605', '179673350750601', '批量删除设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:deleteBatch', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 导出excel
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750606', '179673350750601', '导出excel_设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:exportXls', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 导入excel
INSERT INTO sys_permission(id, parent_id, name, url, component, is_route, component_name, redirect, menu_type, perms, perms_type, sort_no, always_show, icon, is_leaf, keep_alive, hidden, hide_tab, description, create_by, create_time, update_by, update_time, del_flag, rule_flag, status, internal_or_external)
VALUES ('179673350750607', '179673350750601', '导入excel_设备信息表', NULL, NULL, 0, NULL, NULL, 2, 'base:biz_iot_device:importExcel', '1', NULL, 0, NULL, 1, 0, 0, 0, NULL, 'admin', '2026-12-08 20:38:27', NULL, NULL, 0, 0, '1', 0);

-- 角色授权（以 admin 角色为例，role_id 可替换）
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750608', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750601', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750609', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750602', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750610', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750603', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750611', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750604', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750612', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750605', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750613', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750606', NULL, '2026-12-08 20:38:27', '127.0.0.1');
INSERT INTO sys_role_permission (id, role_id, permission_id, data_rule_ids, operate_date, operate_ip) VALUES ('179673350750614', 'f6817f48af4fb3af11b9e8bf182f618b', '179673350750607', NULL, '2026-12-08 20:38:27', '127.0.0.1');