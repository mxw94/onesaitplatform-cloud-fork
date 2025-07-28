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
  },
  {
    key: 'color',
    weight: 12,
    label: 'Color',
    description: 'You can enter a color like black, white, blue,... or in this format #ffffff',
    tableView: true,
    type: 'textfield',
    input: true
  }
];
