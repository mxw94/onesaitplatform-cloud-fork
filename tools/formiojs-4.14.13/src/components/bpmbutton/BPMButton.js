import _ from 'lodash';
import Field from '../_classes/field/Field';
import Input from '../_classes/input/Input';

export default class BPMButtonComponent extends Field {
  static schema(...extend) {
    return Input.schema({
      type: 'bpmbutton',
      label: 'Assign me task',
      key: 'bpmbutton',
      input: true,
      size: 'md',
      leftIcon: '',
      rightIcon: '',
      block: false,
      action: 'submit',
      persistent: 'client-only',
      defaultValue: false,
      disableOnInvalid: false,
      theme: 'primary',
      dataGridLabel: true,
      redirect:'',
      formCode:'',
      bpmaction:'assignmetask',
      wheretaskid:'formdata',
      afteraction:'nothing'
    }, ...extend);
  }

  static get builderInfo() {
    return {
      title: 'BPM Button',
      group: 'advanced',
      icon: 'stop',
      documentation: '/userguide/forms/form-components#button',
      weight: 1,
      schema: BPMButtonComponent.schema()
    };
  }

  constructor(component, options, data) {
    super(component, options, data);
    this.filesUploading = [];
  }

  get defaultSchema() {
    return BPMButtonComponent.schema();
  }

  get inputInfo() {
    const info = super.elementInfo();
    info.type = 'button';
    info.attr.type = (['submit', 'saveState'].includes(this.component.action)) ? 'submit' : 'button';
    this.component.theme = this.component.theme || 'default';
    info.attr.class = `btn btn-${this.component.theme}`;
    /* if (this.component.size) {
      info.attr.class += ` btn-${this.component.size}`;
    } */
    if (this.component.block) {
      info.attr.class += ' btn-block';
    }
    if (this.component.customClass) {
      info.attr.class += ` ${this.component.customClass}`;
    }
    info.content = this.t(this.component.label, { _userInput: true });
    return info;
  }

  get labelInfo() {
    return {
      hidden: true
    };
  }

  set loading(loading) {
    this.setLoading(this.refs.button, loading);
  }

  get skipInEmail() {
    return true;
  }

  // No label needed for buttons.
  createLabel() {}

  createInput(container) {
    this.refs.button = super.createInput(container);
    return this.refs.button;
  }

  get emptyValue() {
    return false;
  }

  getValue() {
    return this.dataValue;
  }

  get clicked() {
    return this.dataValue;
  }

  get defaultValue() {
    return false;
  }

  get className() {
    let className = super.className;
    className += ' form-group';
    return className;
  }

  get oauthConfig() {
    if (_.has(this, 'root.form.config.oauth') && this.component.oauthProvider) {
      return this.root.form.config.oauth[this.component.oauthProvider];
    }
    // Legacy oauth location.
    if (this.component.oauth) {
      return this.component.oauth;
    }
    return false;
  }

  render() {
    if (this.viewOnly || this.options.hideButtons) {
      this._visible = false;
    }
    return super.render(this.renderTemplate('button', {
      component: this.component,
      input: this.inputInfo,
    }));
  }
  getDataFromPath(data,path) {
    if (!data || !path || path.length === 0) {
      return null;
    }
    const p = path.split('.');
    let elem = JSON.parse(JSON.stringify(data));
    for ( var i=0; i<p.length;i++ ) {
      elem = elem[p[i]];
    }
    return elem;
  }
  attachButton() {
    this.addShortcut(this.refs.button);
    let onChange = null;
    let onError = null;
    if (this.component.action === 'submit') {
      this.on('submitButton', () => {
        this.disabled = true;
      }, true);
      this.on('cancelSubmit', () => {
        this.disabled = false;
      }, true);
      this.on('submitError', (message) => {
        const resultMessage = _.isString(message) ? this.t(message) : this.t(this.errorMessage('submitError'));
        this.loading = false;
        this.disabled = false;
        this.hasError = true;
        this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-done');
        this.cleanMessage();
        this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
        this.setContent(this.refs.buttonMessage, resultMessage);
        this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-error-color');
        this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-error-alert');
        this.timeout = setTimeout(() => {
          this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
          this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-hide');
          this.setContent(this.refs.buttonMessage, '');
        }, 10000);
      }, true);

      this.on('fileUploadingStart', (filePromise) => {
        this.filesUploading.push(filePromise);
        this.disabled = true;
        this.setDisabled(this.refs.button, this.disabled);
      }, true);

      this.on('fileUploadingEnd', (filePromise) => {
        const index = this.filesUploading.indexOf(filePromise);
        if (index !== -1) {
          this.filesUploading.splice(index, 1);
        }
        this.disabled = this.shouldDisabled ? true : false;
        this.setDisabled(this.refs.button, this.disabled);
      }, true);

      onChange = (value, isValid) => {
        if (isValid) {
          if (this.hasError) {
            this.hasError = false;
          }
        }
      };
      onError = () => {
        this.hasError = true;
        this.removeClass(this.refs.buttonMessageContainer, 'has-success');
        this.addClass(this.refs.buttonMessageContainer, 'has-error');
        this.setContent(this.refs.buttonMessage, this.t(this.errorMessage('submitError')));
        this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-done');
        this.cleanMessage();
        this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
        this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-error-color');
        this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-error-alert');
        this.refs.buttonMessageContainer.children[0].children[1].innerHTML=this.t('Error');
        this.timeout = setTimeout(() => {
          this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
          this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-hide');
          this.refs.buttonMessageContainer.children[0].children[1].innerHTML='';
          this.setContent(this.refs.buttonMessage, '');
        }, 10000);
      };
    }

    if (this.component.action === 'url') {
      this.on('requestButton', () => {
        this.disabled = true;
      }, true);
      this.on('requestDone', () => {
        this.loading = false;
        this.disabled = false;
      }, true);
    }

    this.on('change', (value, flags) => {
      let isValid = value.isValid;
      const isSilent = flags && flags.silent;
      //check root validity only if disableOnInvalid is set and when it is not possible to make submission because of validation errors
      if (flags && flags.noValidate && (this.component.disableOnInvalid || this.hasError)) {
        isValid = flags.rootValidity || (this.root ? this.root.checkValidity(this.root.data, null, null, true) : true);
        flags.rootValidity = isValid;
      }
      this.isDisabledOnInvalid = this.component.disableOnInvalid && (isSilent || !isValid);
      this.disabled = this.shouldDisabled;
      this.setDisabled(this.refs.button, this.disabled);

      if (onChange) {
        onChange(value, isValid);
      }
    }, true);

    this.on('error', () => {
      this.loading = false;
      this.disabled = false;
      if (onError) {
        onError();
      }
    }, true);

    if (this.component.saveOnEnter) {
      this.root.addEventListener(this.root.element, 'keyup', (event) => {
        if (event.keyCode === 13) {
          this.onClick.call(this, event);
        }
      });
    }
    this.addEventListener(this.refs.button, 'click', this.onClick.bind(this));
    this.addEventListener(this.refs.buttonMessageContainer, 'click', () => {
      if (this.refs.buttonMessageContainer.classList.contains('has-error')) {
        if (this.root && this.root.alert) {
          this.scrollIntoView(this.root.alert);
        }
      }
    });

    this.disabled = this.shouldDisabled;
    this.setDisabled(this.refs.button, this.disabled);

    /* function getUrlParameter(name) {
      name = name.replace(/[[]/, '\\[').replace(/[\]]/, '\\]');
      const regex = new RegExp(`[\\?&]${name}=([^&#]*)`);
      const results = regex.exec(location.search);
      if (!results) {
        return results;
      }
      return decodeURIComponent(results[1].replace(/\+/g, ' '));
    } */
  }

  get shouldDisabled() {
    return super.shouldDisabled || !!this.filesUploading?.length || this.isDisabledOnInvalid;
  }

  attach(element) {
    this.loadRefs(element, {
      button: 'single',
      buttonMessageContainer: 'single',
      buttonMessage: 'single'
    });

    const superAttach = super.attach(element);
    this.attachButton();
    return superAttach;
  }
  /* eslint-enable max-statements */

  detach(element) {
    if (element && this.refs.button) {
      this.removeShortcut(this.refs.button);
    }
    super.detach();
  }

  filterDataFields() {
    if (this.component.filtersubmission) {
      if (this.component.submissionfieldslist && this.component.submissionfieldslist.length > 0 ) {
        window.submissionfieldslist = { ...this.component.submissionfieldslist };
      }
    }
  }

  makeSubmit() {
  if (this.disabled || this.options.attachMode === 'builder') {
        return;
      }
      window.buttonclicked = this.component.key;
      window.buttonJustCreate = this.component.justCreate;
      this.loading = true;
      this.emit('submitButton', {
        state: this.component.state || 'submitted',
        component: this.component,
        instance: this
      });
  }

  onClick(event) {
    this.triggerReCaptcha();
    // Don't click if disabled or in builder mode.
    if (this.disabled || this.options.attachMode === 'builder') {
      return;
    }
    if (this.component.action !== 'submit' && this.component.showValidations) {
      this.emit('checkValidity', this.data);
    }
    window.buttonclicked = this.component.key;
    window.buttonJustCreate = this.component.justCreate;
    this.filterDataFields();
    event.preventDefault();
    event.stopPropagation();
    // Get notebook authorizations
    const request1 = new XMLHttpRequest();
    const endPath  = this.component.bpmaction === 'assignmetask'?'/claim':'/complete';
    let idTask ='';
    if (this.component.wheretaskid === 'formdata') {
      try {
        idTask = this.getDataFromPath( this.parent.submission.data,this.component.idtaskformdata.replace(/ /g, '').replace('{{', '').replace('}}', ''));
      }
      catch (error) {
        idTask = this.interpolate(this.component.idtaskformdata);
      }
    }
    else {
      const queryString = window.parent.location.search;
      const urlParams = new URLSearchParams(queryString);
      idTask = urlParams.get(this.component.idtaskqueryparameter);
    }
    let token = '';
    if (sessionStorage.sessionToken) {
      token = sessionStorage.sessionToken;
    }
    else if (window.authorization  && window.authorization.token_type && window.authorization.token_type.toUpperCase() === 'BEARER' ) {
      token = window.authorization.access_token;
    }
    else if (window.authorization  && !window.authorization.token_type && window.authorization.access_token ) {
      token = window.authorization.access_token;
    }
    request1.open('POST', `/bpm-engine/engine-rest/task/${idTask}${endPath}`, false); // `false` makes the request synchronous
    request1.setRequestHeader('Content-Type', 'application/json');
    request1.setRequestHeader('Authorization', `Bearer ${token}`);
    const tokenParts = token.split('.');
    const payload = JSON.parse(atob(tokenParts[1]));
    request1.send(JSON.stringify({ userId:payload.username }));
    if (request1.status === 200 || request1.status === 204) {
      this.showMessageSuccess('Success');
      switch (this.component.afteraction) {
        case 'gotoform':
          if (window.redirectBy && window.redirectBy === 'events') {
            this.emit('redirect', { formcode: this.component.formCode, dataoid: null });
          }
          else {
            var url = `${window.showformbase}/${this.component.formCode}`;
            window.location.href = url;
          }
        break;
        case 'gotourl':
          if ( this.component.redirect.includes('http') ) {
            window.location.href = this.component.redirect;
          }
          else {
            window.location.href = window.appbase + this.component.redirect;
          }
        break;
        case 'goback':
          if (window.redirectBy && window.redirectBy === 'events') {
            this.emit('historyback',{});
          }
          else {
            window.history.back();
          }
        break;
      }
    }
    else {
      this.showMessageError('An error has occurred');
    }
  }

  cleanMessage() {
    this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-hide');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-error-alert');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-success-alert');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-info-alert');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-error-color');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-success-color');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-warning-color');
    this.removeClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-info-color');
    this.refs.buttonMessageContainer.children[0].children[1].innerHTML='';
  }

  showMessage(message) {
    this.showMessageByType(message,'default');
  }
  showMessageSuccess(message) {
    this.showMessageByType(message,'success');
  }
  showMessageInfo(message) {
    this.showMessageByType(message,'info');
  }
  showMessageWarning(message) {
    this.showMessageByType(message,'warning');
  }

  showMessageByType(message,type) {
    const resultMessage = _.isString(message) ? this.t(message) : this.t('complete');
    this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
    this.cleanMessage();
    this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-done');
    if (type==='success') {
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-success-color');
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-success-alert');
      this.refs.buttonMessageContainer.children[0].children[1].innerHTML=this.t('Success');
    }
    else if (type==='info') {
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-info-color');
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-info-alert');
      this.refs.buttonMessageContainer.children[0].children[1].innerHTML=this.t('Info');
    }
    else if (type==='warning') {
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-warning-color');
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-info-alert');
      this.refs.buttonMessageContainer.children[0].children[1].innerHTML=this.t('Warning');
    }
    this.setContent(this.refs.buttonMessage, resultMessage);
    this.timeout = setTimeout(() => {
      this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-done');
      this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-hide');
      this.setContent(this.refs.buttonMessage, '');
      this.refs.buttonMessageContainer.children[0].children[1].innerHTML='';
    }, 10000);
  }
  showMessageError(message) {
      const resultMessage = _.isString(message) ? this.t(message) : this.t(this.errorMessage('submitError'));
      this.hasError = true;
      this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-done');
      this.cleanMessage();
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'message-icon-error-color');
      this.addClass(this.refs.buttonMessageContainer.children[0].children[0], 'op-icon-error-alert');
      this.refs.buttonMessageContainer.children[0].children[1].innerHTML=this.t('Error');
      this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
      this.setContent(this.refs.buttonMessage, resultMessage);
      this.timeout = setTimeout(() => {
        this.removeClass(this.refs.buttonMessageContainer, 'formio-button-message-container-show-error');
        this.addClass(this.refs.buttonMessageContainer, 'formio-button-message-container-hide');
        this.setContent(this.refs.buttonMessage, '');
      }, 10000);
  }

  focus() {
    if (this.refs.button) {
      this.refs.button.focus();
    }
  }

  triggerReCaptcha() {
    if (!this.root) {
      return;
    }

    let recaptchaComponent;

    this.root.everyComponent((component)=> {
      if ( component.component.type === 'recaptcha' &&
        component.component.eventType === 'buttonClick' &&
        component.component.buttonKey === this.component.key) {
          recaptchaComponent = component;
        }
    });

    if (recaptchaComponent) {
      recaptchaComponent.verify(`${this.component.key}Click`);
    }
  }
}
