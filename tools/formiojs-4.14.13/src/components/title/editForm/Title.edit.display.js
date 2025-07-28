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
    input: true,
    editor: 'ace',
    rows: 10,
    as: 'html',
    label: 'Html content',
    tooltip: 'The HTML content of this HTML element.',
    defaultValue: '<div class="well">Content</div>',
    hidden: true,
    key: 'content',
    weight: 80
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
    weight: 10,
    key: 'typeOfTitle',
    label: 'Type of title',
    widget: 'choicesjs',
    tableView: true,
    data: {
      values: [
        {
          label: 'Main Title',
          value: 'h1'
        },
        {
          label: 'Primary Subtitle',
          value: 'h2'
        },
        {
          label: 'Secondary Subtitle',
          value: 'h3'
        },
        {
          label: 'Tertiary Subtitle',
          value: 'h4'
        },
        {
          label: 'Quaternary Subtitle',
          value: 'h5'
        },
        {
          label: 'Quinary Subtitle',
          value: 'h6'
        }
      ]
    },
    dataType: 'string',
    searchEnabled: false,
    validate: {
      required: true
    },
    type: 'select',
    input: true,
    defaultValue: 'h3'
  },
  {
    weight: 11,
    type: 'checkbox',
    label: 'Bold',
    key: 'bold',
    input: true
  },
  {
    key: 'color',
    weight: 12,
    label: 'Color',
    description: 'You can enter a color like black, white, blue,... or in this format #ffffff',
    tableView: true,
    type: 'textfield',
    input: true
  },
  {
    key: 'textAlign',
    weight: 13,
    label: 'Text align',
    widget: 'choicesjs',
    tableView: true,
    data: {
      values: [
        {
          label: 'Left',
          value: 'left'
        },
        {
          label: 'Right',
          value: 'right'
        },
        {
          label: 'Center',
          value: 'center'
        },
        {
          label: 'Justify',
          value: 'justify'
        }
      ]
    },
    type: 'select',
    input: true
  }
];
