import Component from '../_classes/component/Component';
import { eachComponent } from '../../utils/utils';
import _ from 'lodash';

export default class TitleComponent extends Component {
  static schema(...extend) {
    return Component.schema({
      label: 'Title',
      type: 'title',
      tag: 'div',
      attrs: [],
      content: '',
      input: false,
      persistent: false
    }, ...extend);
  }

  static get builderInfo() {
    return {
      title: 'Title',
      group: 'basic',
      icon: 'font',
      weight: 0,
      documentation: '/userguide/forms/basic-components#html-element',
      schema: TitleComponent.schema()
    };
  }

  get defaultSchema() {
    return TitleComponent.schema();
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
    var style='';
    if (this.component.bold) {
      style='font-weight: bold;';
    }
    if (this.component.color && this.component.color.trim().length>0) {
      style+=`color: ${this.component.color};`;
    }
    if (this.component.textAlign && this.component.textAlign.trim().length>0) {
      style+=`text-align: ${this.component.textAlign};`;
    }
    var title = `<${this.component.typeOfTitle} style="${style}">${this.t(this.label)}</${this.component.typeOfTitle}>`;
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
      content: title,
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
