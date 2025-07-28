export default [
  {
    key: 'labelPosition',
    ignore: true
  },
  {
    key: 'placeholder',
    ignore: true
  },
  {
    key: 'description',
    ignore: true
  },
  {
    key: 'tooltip',
    ignore: true
  },
  {
    key: 'hideLabel',
    ignore: true
  },
  {
    key: 'autofocus',
    ignore: true
  },
  {
    key: 'disabled',
    ignore: true
  },
  {
    key: 'tabindex',
    ignore: true
  },
  {
    key: 'tableView',
    ignore: true
  },
  {
    key:'modalEdit',
    ignore:true
  },
  {
    type: 'textfield',
    input: true,
    key: 'tag',
    weight: 50,
    label: 'HTML Tag',
    hidden: true,
    placeholder: 'HTML Element Tag',
    tooltip: 'The tag of this HTML element.'
  },
  {
    type: 'textfield',
    input: true,
    key: 'className',
    weight: 60,
    label: 'CSS Class',
    placeholder: 'CSS Class',
    tooltip: 'The CSS class for this HTML element.'
  },
  {
    type: 'datagrid',
    input: true,
    label: 'Attributes',
    key: 'attrs',
    tooltip: 'The attributes for this HTML element. Only safe attributes are allowed, such as src, href, and title.',
    hidden: true,
    weight: 70,
    components: [
      {
        label: 'Attribute',
        key: 'attr',
        input: true,
        type: 'textfield'
      },
      {
        label: 'Value',
        key: 'value',
        input: true,
        type: 'textfield'
      }
    ]
  },
  {
    type: 'textarea',
    key: 'initialLogic',
    label: 'Javascript content',
    tooltip: 'The Javascript content of this HTML element. use the variable window as a global context variable to define functions and variables that need to be used in the html part example: window.functionA = function(){...} and then it can be used in a button for example like this onclick = window.functionA()',
    rows: 5,
    editor: 'ace',
    input: true,
    hidden: true,
    weight: 81,
    placeholder: "data['mykey'] = data['anotherKey']; "
  },
  {
    weight: 85,
    type: 'checkbox',
    label: 'Refresh On Change',
    tooltip: 'Rerender the field whenever a value on the form changes.',
    key: 'refreshOnChange',
    hidden: true,
    input: true
  },{
    key: 'typeMessage',
    weight: 10,
    label: 'Type Message',
    widget: 'choicesjs',
    tableView: true,
    data: {
      values: [
        {
          label: 'Primary',
          value: 'alert-primary'
        },
        {
          label: 'Secondary',
          value: 'alert-secondary'
        },
        {
          label: 'Success',
          value: 'alert-success'
        },
        {
          label: 'Danger',
          value: 'alert-danger'
        },
        {
          label: 'Warning',
          value: 'alert-warning'
        },
        {
          label: 'Info',
          value: 'alert-info'
        },
        {
          label: 'Light',
          value: 'alert-light'
        },
        {
          label: 'Dark',
          value: 'alert-dark'
        }
      ]
    },
    validate: {
      required: true
    },
    type: 'select',
    input: true,
    defaultValue: 'alert-info'
  },
  {
    weight: 5,
    key: 'content',
    label: 'Message',
    editor: 'ckeditor',
    tableView: true,
    autoExpand:false,
    type: 'textarea',
    input: true,
    isUploadEnabled: false,
    as: 'html',
    defaultValue:''
  }
];
