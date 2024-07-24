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
    key: 'autofocus',
    ignore: true
  },
  {
    key: 'tooltip',
    ignore: true
  },
  {
    key: 'tabindex',
    ignore: true
  },
  {
    key: 'disabled',
    ignore: true
  },
  {
    key: 'tableView',
    ignore: true
  },
   {
    type: 'textarea',
    key: 'initialLogic',
    label: 'Initial logic',
    tooltip: 'Throws this logic when you load the tabs initially.',
    rows: 5,
    editor: 'ace',
    input: true,
    weight: 120,
    placeholder: "data['mykey'] = data['anotherKey'];"
  },
  {
    type: 'editgrid',
    input: true,
    key: 'components',
    weight: 50,
    label: 'Tabs',
    description: 'Tabs',
    templates: {
      header: '<div class="row">\n  <div class="col-sm-3">Label</div>\n<div class="col-sm-3">Key</div></div>',
      row: '<div class="row">\n <div class="col-sm-3">\n {{ flattenedComponents.label.getView(row.label) }}\n </div>\n <div class="col-sm-3">\n {{ flattenedComponents.key.getView(row.key) }}\n </div>\n {% if (!instance.disabled)    { %}\n <div class="col-sm-3">\n <div class="btn-group pull-right">\n <button class="btn btn-default btn-light btn-sm editRow"><i class="{{ iconClass("edit") }}"></i></button>\n {%            if (!instance.hasRemoveButtons || instance.hasRemoveButtons()) { %}\n <button                class="btn btn-danger btn-sm removeRow"><i class="{{ iconClass("trash") }}"></i></button>\n {% } %}\n        </div>\n </div>\n {% } %}\n </div>'
    },
    components: [
        {
          type: 'textfield',
          input: true,
          key: 'label',
          label: 'Label'
        },
        {
          type: 'textfield',
          input: true,
          key: 'key',
          label: 'Key',
          allowCalculateOverride: true,
          calculateValue: { _camelCase: [{ var: 'row.label' }] }
        }, {
          type: 'textarea',
          key: 'custom',
          label: 'On Click TAB Logic',
          tooltip: 'Ejecute this logic when tab is clicked.',
          rows: 5,
          editor: 'ace',
          input: true,
          weight: 120,
          placeholder: "data['mykey'] = data['anotherKey'];"
        }],
      defaultValue: []
    },
  {
    weight: 1100,
    type: 'checkbox',
    label: 'Vertical Layout',
    tooltip: 'Make this field display in vertical orientation.',
    key: 'verticalLayout',
    input: true
  },
];
