import {BasicColumn} from '/@/components/Table';
import {FormSchema} from '/@/components/Table';
import { rules} from '/@/utils/helper/validator';
import { render } from '/@/utils/common/renderUtils';
import { getWeekMonthQuarterYear } from '/@/utils';
//列表数据
export const columns: BasicColumn[] = [
   {
    title: '设备id',
    align:"center",
    dataIndex: 'deviceId'
   },
   {
    title: '设备mac',
    align:"center",
    dataIndex: 'deviceMac'
   },
   {
    title: '设备名字',
    align:"center",
    dataIndex: 'deviceName'
   },
   {
    title: '设备类型',
    align:"center",
    dataIndex: 'deviceType'
   },
   {
    title: '安装点位',
    align:"center",
    dataIndex: 'location'
   },
   {
    title: '最近通信时间',
    align:"center",
    dataIndex: 'lastSeenTime'
   },
   {
    title: '是否启用',
    align:"center",
    dataIndex: 'enabled_dictText'
   },
   {
    title: '备注',
    align:"center",
    dataIndex: 'remark'
   },
   {
    title: '创建人',
    align:"center",
    dataIndex: 'createBy'
   },
   {
    title: '租户id',
    align:"center",
    dataIndex: 'tenantId'
   },
];
//查询数据
export const searchFormSchema: FormSchema[] = [
  {
    label: "设备id",
    field: "deviceId",
    component: 'JInput',
  },
  {
    label: "设备mac",
    field: "deviceMac",
    component: 'JInput',
  },
  {
    label: "设备名字",
    field: "deviceName",
    component: 'JInput',
  },
	{
      label: "设备类型",
      field: 'deviceType',
      component: 'Input',
      //colProps: {span: 6},
 	},
     {
      label: "最近通信时间",
      field: "lastSeenTime",
      component: 'RangePicker',
      componentProps: {
          valueType: 'Date',
          showTime:true
      },
      //colProps: {span: 6},
	},
	{
      label: "是否启用",
      field: 'enabled',
      component: 'JSelectMultiple',
      componentProps:{
      },
      //colProps: {span: 6},
 	},
];
//表单数据
export const formSchema: FormSchema[] = [
  {
    label: '设备id',
    field: 'deviceId',
    component: 'Input',
    dynamicRules: ({model,schema}) => {
          return [
                 { required: true, message: '请输入设备id!'},
          ];
     },
  },
  {
    label: '设备mac',
    field: 'deviceMac',
    component: 'Input',
    dynamicRules: ({model,schema}) => {
          return [
                 { required: true, message: '请输入设备mac!'},
          ];
     },
  },
  {
    label: '设备名字',
    field: 'deviceName',
    component: 'Input',
    dynamicRules: ({model,schema}) => {
          return [
                 { required: true, message: '请输入设备名字!'},
          ];
     },
  },
  {
    label: '设备类型',
    field: 'deviceType',
    component: 'Input',
  },
  {
    label: '安装点位',
    field: 'location',
    component: 'Input',
  },
  {
    label: '最近通信时间',
    field: 'lastSeenTime',
    component: 'DatePicker',
    componentProps: {
       showTime: true,
       valueFormat: 'YYYY-MM-DD HH:mm:ss'
     },
  },
  {
    label: '是否启用',
    field: 'enabled',
    component: 'JDictSelectTag',
    componentProps:{
        dictCode:"",
     },
  },
  {
    label: '备注',
    field: 'remark',
    component: 'Input',
  },
  {
    label: '创建人',
    field: 'createBy',
    component: 'Input',
    dynamicDisabled:true
  },
  {
    label: '租户id',
    field: 'tenantId',
    component: 'Input',
  },
	// TODO 主键隐藏字段，目前写死为ID
	{
	  label: '',
	  field: 'id',
	  component: 'Input',
	  show: false
	},
];

// 高级查询数据
export const superQuerySchema = {
  deviceId: {title: '设备id',order: 0,view: 'text', type: 'string',},
  deviceMac: {title: '设备mac',order: 1,view: 'text', type: 'string',},
  deviceName: {title: '设备名字',order: 2,view: 'text', type: 'string',},
  deviceType: {title: '设备类型',order: 3,view: 'text', type: 'string',},
  location: {title: '安装点位',order: 4,view: 'text', type: 'string',},
  lastSeenTime: {title: '最近通信时间',order: 5,view: 'datetime', type: 'string',},
  enabled: {title: '是否启用',order: 6,view: 'list', type: 'string',dictCode: '',},
  remark: {title: '备注',order: 7,view: 'text', type: 'string',},
  createBy: {title: '创建人',order: 8,view: 'text', type: 'string',},
  tenantId: {title: '租户id',order: 9,view: 'text', type: 'string',},
};

/**
* 流程表单调用这个方法获取formSchema
* @param param
*/
export function getBpmFormSchema(_formData): FormSchema[]{
  // 默认和原始表单保持一致 如果流程中配置了权限数据，这里需要单独处理formSchema
  return formSchema;
}