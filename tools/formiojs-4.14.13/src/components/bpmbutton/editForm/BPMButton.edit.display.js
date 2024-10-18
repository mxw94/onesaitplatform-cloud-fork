import BuilderUtils from '../../../utils/builder';
import _ from 'lodash';

export default [
  {
    key: 'labelPosition',
    ignore: true,
  },
  {
    key: 'placeholder',
    ignore: true,
  },
  {
    key: 'hideLabel',
    ignore: true,
  },
  {
    type: 'select',
    key: 'bpmaction',
    label: 'BPM Action',
    input: true,
    dataSrc: 'values',
    weight: 100,
    tooltip: 'This is the action to be performed by this button.',
    data: {
      values: [
        { label: 'Assign me task', value: 'assignmetask' },
        { label: 'Complete task', value: 'completetask' }
      ],
    },
  },
  {
    type: 'select',
    key: 'wheretaskid',
    label: 'where should the task ID be obtained from?',
    input: true,
    dataSrc: 'values',
    weight: 112,
    tooltip: 'Select form data if you want to get the task ID from the context or form data or query parameter if you want to get it from the queryparam of the url',
    data: {
      values: [
        { label: 'Form data', value: 'formdata' },
        { label: 'Query Parameter', value: 'queryparameter' }
      ],
    },
  },
  {
    type: 'textfield',
    key: 'idtaskformdata',
    label: 'Task ID from Form Data',
    input: true,
    placeholder: 'Id Task like {{data.property}}',
    tooltip: 'Identifier of the record with which the form will be loaded, you can use a property name from another form field',
    weight: 113,
    conditional: {
      json: { '===': [{ var: 'data.wheretaskid' }, 'formdata'] },
    },
  },
  {
    type: 'textfield',
    key: 'idtaskqueryparameter',
    label: 'Task ID from URL query Param',
    input: true,
    placeholder: 'URL query parameter',
    tooltip: 'Write the query parameter that will contain the Task ID',
    weight: 113,
    conditional: {
      json: { '===': [{ var: 'data.wheretaskid' }, 'queryparameter'] },
    },
  },
  {
    type: 'select',
    key: 'afteraction',
    label: 'After action taken',
    input: true,
    dataSrc: 'values',
    weight: 109,
    tooltip: 'Select what to do after performing the action',
    data: {
      values: [
        { label: 'Nothing', value: 'nothing' },
        { label: 'Go back', value: 'goback' },
        { label: 'Go to FORM', value: 'gotoform' },
        { label: 'Go to URL', value: 'gotourl' }
      ],
    },
  },
  {
    type: 'select',
    input: true,
    dataSrc: 'url',
    data: {
      url: '../api/forms/minimumDatalist'
    },
    searchEnabled: false,
    template: '<span>{{ item.code }}</span>',
    widget: 'choicesjs',
    tooltip: 'Enter the code of the form to which you will be redirected after submission',
    disableLimit: true,
    label: 'Form Code',
    valueProperty: 'code',
    key: 'formCode',
    weight: 110,
    lazyLoad: false,
    conditional: {
      json: { '===': [{ var: 'data.afteraction' }, 'gotoform'] },
    },
  },
  {
    type: 'textfield',
    key: 'redirect',
    label: 'Redirect',
    input: true,
    placeholder: 'Enter path to redirect',
    tooltip: 'Redirect the browser to a new page you can write host + path like https://onesaitplatform.com/path or only path like /path',
    weight: 110,
    conditional: {
      json: { '===': [{ var: 'data.afteraction' }, 'gotourl'] },
    },
  },
  {
    type: 'checkbox',
    input: true,
    inputType: 'checkbox',
    key: 'showValidations',
    label: 'Show Validations',
    weight: 115,
    tooltip: 'When the button is pressed, show any validation errors on the form.',
    conditional: {
      json: { '!==': [{ var: 'data.action' }, 'submit'] },
    },
  },
  /* {
    type: 'datagrid',
    key: 'headers',
    input: true,
    weight: 130,
    label: 'Headers',
    addAnother: 'Add Header',
    tooltip: 'Headers Properties and Values for your request',
    components: [
      {
        key: 'header',
        label: 'Header',
        input: true,
        type: 'textfield',
      },
      {
        key: 'value',
        label: 'Value',
        input: true,
        type: 'textfield',
      }
    ],
    conditional: {
      json: { '===': [{ var: 'data.action' }, 'url'] },
    },
  }, */
  {
    type: 'select',
    key: 'theme',
    label: 'Theme',
    input: true,
    tooltip: 'The color theme of this button.',
    dataSrc: 'values',
    weight: 140,
    data: {
      values: [
        { label: 'Primary', value: 'primary' },
        { label: 'Secondary', value: 'secondary' },
        { label: 'Info', value: 'info' },
        { label: 'Success', value: 'success' },
        { label: 'Danger', value: 'danger' },
        { label: 'Warning', value: 'warning' },
      ],
    },
  },
  {
    type: 'textfield',
    key: 'leftIcon',
    label: 'Left Icon',
    input: true,
    placeholder: 'Enter icon classes',
    tooltip: "This is the full icon class string to show the icon. Example: 'fa fa-plus or op-icon-plus'",
    weight: 160,
  },
  {
    type: 'textfield',
    key: 'rightIcon',
    label: 'Right Icon',
    input: true,
    placeholder: 'Enter icon classes',
    tooltip: "This is the full icon class string to show the icon. Example: 'fa fa-plus or op-icon-plus'",
    weight: 170,
  },
  {
    type: 'select',
    input: true,
    weight: 180,
    label: 'Shortcut',
    key: 'shortcut',
    tooltip: 'Shortcut for this component.',
    dataSrc: 'custom',
    valueProperty: 'value',
    customDefaultValue: () => '',
    template: '{{ item.label }}',
    data: {
      custom(context) {
        return BuilderUtils.getAvailableShortcuts(
          _.get(context, 'instance.options.editForm', {}),
          _.get(context, 'instance.options.editComponent', {})
        );
      },
    },
  },
  {
    type: 'checkbox',
    key: 'block',
    label: 'Block Button',
    input: true,
    weight: 155,
    tooltip: 'This control should span the full width of the bounding container.',
  },
  {
    type: 'checkbox',
    key: 'disableOnInvalid',
    label: 'Disable on Form Invalid',
    tooltip: 'This will disable this field if the form is invalid.',
    input: true,
    weight: 620,
  }
];
