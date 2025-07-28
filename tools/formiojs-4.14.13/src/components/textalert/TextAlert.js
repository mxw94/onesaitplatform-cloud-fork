import Component from '../_classes/component/Component';
import { eachComponent } from '../../utils/utils';
import _ from 'lodash';

export default class TextAlertComponent extends Component {
  static schema(...extend) {
    return Component.schema({
      label: 'Alert Message',
      type: 'textalert',
      tag: 'div',
      attrs: [],
      content: '',
      input: false,
      persistent: false
    }, ...extend);
  }

  static get builderInfo() {
    return {
      title: 'Alert message',
      group: 'layout',
      icon: 'exclamation',
      weight: 0,
      documentation: '/userguide/forms/basic-components#html-element',
      schema: TextAlertComponent.schema()
    };
  }

  get defaultSchema() {
    return TextAlertComponent.schema();
  }

  get content() {
    if (this.builderMode) {
      return this.component.content;
    }

    // i18n returns error exactly with word 'select', spaces will be trimmed
    if (this.component.content.replace(/(<(\/?[^>]+)>)/g, '').trim() === 'select') {
      return ` ${this.component.content} `;
    }

    const submission = _.get(this.root, 'submission', {});
    const content = this.component.content ? this.interpolate(this.component.content, {
      metadata: submission.metadata || {},
      submission: submission,
      data: this.rootValue,
      row: this.data
    }) : '';
    return this.sanitize(content, this.shouldSanitizeValue);
  }

  get singleTags() {
    return ['br', 'img', 'hr'];
  }

  checkRefreshOn(changed) {
    super.checkRefreshOn(changed);
    if (!this.builderMode && this.component.refreshOnChange && this.element &&
      !_.isUndefined(changed) && ((_.isBoolean(changed) && changed) || !_.isEmpty(changed)) &&
      this.conditionallyVisible(this.data, this.row)) {
      this.setContent(this.element, this.renderContent());
    }
  }

  renderContent() {
    const submission = _.get(this.root, 'submission', {});
    var messageClass='alert';
    if (this.component.typeMessage && this.component.typeMessage.trim().length>0) {
      messageClass+=` ${this.component.typeMessage}`;
    }
    var text = `<div  class="${messageClass}" role="alert">${this.content}</div>`;
    return this.renderTemplate('html', {
      component: this.component,
      tag: this.component.tag,
      attrs: (this.component.attrs || []).map((attr) => {
        return {
          attr: attr.attr,
          value: this.interpolate(attr.value, {
            metadata: submission.metadata || {},
            submission: submission,
            data: this.rootValue,
            row: this.data
          })
        };
      }),
      content: text,
      singleTags: this.singleTags,
    });
  }

  render() {
    this.executeInitialLogicHtml();
    return super.render(this.renderContent());
  }

  executeInitialLogicHtml() {
    var that = this;
    if (typeof that.component.initialLogic !== 'undefined') {
      setTimeout(function() {
        const form = that.getRoot();
        const flattened = {};
        const components = {};
        if (window.attachMode === 'builder') return;
        if (form) {
          eachComponent(form.components, (componentWrapper, path) => {
            const component = componentWrapper.component || componentWrapper;
            flattened[path] = component;
            components[component.key] = component;
          }, true);
          that.evaluate(that.component.initialLogic, {
            form,
            flattened,
            components
          });
          that.triggerChange();
        }
      }, 1);
    }
  }

  attach(element) {
    this.loadRefs(element, { html: 'single' });
    return super.attach(element);
  }
}
