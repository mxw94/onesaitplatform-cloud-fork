import Component from '../_classes/component/Component';
import _ from 'lodash';

export default class TablePagComponent extends Component {
  static schema(...extend) {
    return Component.schema({
      label: 'TablePag',
      type: 'tablepag',
      tag: 'div',
      attrs: [],
      content: '<div></div>',
      datasource: '',
      idPath: '',
      formCode: '',
      input: false,
      renders:0,
      persistent: false
    }, ...extend);
  }

  static get builderInfo() {
    return {
      title: 'Paginated Table',
      group: 'data',
      icon: 'list-alt',
      weight: 0,
      documentation: '/userguide/forms/layout-components#html-element',
      schema: TablePagComponent.schema()
    };
  }

  get defaultSchema() {
    return TablePagComponent.schema();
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
      // this.setContent(this.element, this.renderContent());
      this.renderContentDatasource();
    }
  }

  getDataFromPath(data, path) {
    if (!data || !path || path.length === 0) {
      return null;
    }
    const p = path.split('.');
    let elem = JSON.parse(JSON.stringify(data));
    for (var i = 0; i < p.length; i++) {
      if (elem[p[i]] || typeof elem[p[i]] ==='boolean') {
        elem = elem[p[i]];
      }
      else {
        elem = '';
        break;
      }
    }
    return elem;
  }

  renderContentDatasource() {
    var that = this;
    that.pagSelected = 1;
    var base = window.showformbasetable;
    var filters = [];
    const numbersTypes = ['number','long','integer'];
    // select datasource
    const datasource = this.component.typedatasource === 'datasource' ? this.component.dsDatasource : this.component.dsEntity;
    const submission = _.get(this.root, 'submission', {});
    // create filters
    if (this.component.filters) {
      for (let i = 0; i < this.component.filters.length; i++) {
        let field = null;
        let value = this.component.filters[i].value ? this.interpolate(this.component.filters[i].value, {
          metadata: submission.metadata || {},
          submission: submission,
          data: this.rootValue,
          row: this.data
        }) : '';
        if (this.component.typedatasource === 'datasource') {
          field = this.component.filters[i].dsParamDatasource.name;
          // cast for field type like add double quotes
          if (this.component.filters[i].dsParamDatasource.type && this.component.filters[i].dsParamDatasource.type.toLowerCase()==='string') {
            value = `'${value}'`;
          }
          else if (this.component.filters[i].dsParamDatasource.type && numbersTypes.includes(this.component.filters[i].dsParamDatasource.type.toLowerCase())) {
            value = Number(value);
          }
        }
        else {
          field = this.component.filters[i].dsParamEntity.name;
          if (this.component.filters[i].dsParamEntity.type && this.component.filters[i].dsParamEntity.type.toLowerCase()==='string') {
            value = `'${value}'`;
          }
          else if (this.component.filters[i].dsParamEntity.type && numbersTypes.includes(this.component.filters[i].dsParamEntity.type.toLowerCase())) {
            value = Number(value);
          }
        }
        value = value.replaceAll('&#39;',"'");
        value = value.replaceAll('&quot;','"');
        value = value.replaceAll('&amp;','&');
        value = value.replaceAll('&#x2F;','/');
        value = value.replaceAll('&gt;','>');
        value = value.replaceAll('&lt;','<');
        const filter = { 'field': field, 'op': this.component.filters[i].filterOperator, 'exp': value };
        filters.push(filter);
      }
    }
    var params = [];
    if (this.component.dsParameters && this.component.typedatasource === 'datasource') {
      for (let i = 0; i < this.component.dsParameters.length; i++) {
        const field = this.component.dsParameters[i].param;
        let value = this.component.dsParameters[i].value ? this.interpolate(this.component.dsParameters[i].value, {
          metadata: submission.metadata || {},
          submission: submission,
          data: this.rootValue,
          row: this.data
        }) : '';
        value = value.replaceAll('&#39;',"'");
        value = value.replaceAll('&quot;','"');
        value = value.replaceAll('&amp;','&');
        value = value.replaceAll('&#x2F;','/');
        value = value.replaceAll('&gt;','>');
        value = value.replaceAll('&lt;','<');
        const param = { 'field': field, 'value': value };
        params.push(param);
      }
    }
    window.from(datasource, this.component.typedatasource).where(filters).param(params).exec().then(function(data) {
      that.datasourceData = data;
      that.renderData(that, base, false);
    });
  }
  emitRedirect(formcod, oid) {
    var message = { formcode: formcod, dataoid: oid };
    this.emit('redirect', message);
  }

  orderByth(orderBy) {
    window.listThatTable.renderData(window.listThatTable, window.showformbasetable, true, orderBy);
  }

  renderData(that, base, isSearch, orderBy) {
    var inputSearch = document.getElementById(`inputsearch${this.id}`).value;
    var data;
    const submission = _.get(this.root, 'submission', {});
    if (inputSearch && inputSearch.trim().length > 0) {
      data = that.datasourceData.filter(element => JSON.stringify(element).indexOf(inputSearch) >= 0);
    }
    else {
      data = that.datasourceData;
    }
    that.dataforPagination = data;
    if (isSearch) {
      that.pagSelected = 1;
    }
    if (typeof orderBy === 'number' ) {
      if (typeof window.tableorderby !== 'number' ) {
        window.tableorderby = orderBy;
        window.tabledesc = true;
      }
      else {
        if (window.tableorderby === orderBy) {
          window.tabledesc = !window.tabledesc;
          window.tableorderby = orderBy;
        }
        else {
          window.tabledesc = true;
          window.tableorderby = orderBy;
        }
      }
    }
    //order data
     if (typeof window.tableorderby === 'number') {
      if (!window.tabledesc) {
        data = _.sortBy(data,[(o)=>that.getDataFromPath(o, that.component.attrs[window.tableorderby].value)]);
      }
      else {
        data = _.sortBy(data,[(o)=>that.getDataFromPath(o, that.component.attrs[window.tableorderby].value)]).reverse();
      }
     }
    var ths = '';
    for (let i = 0; i < that.component.attrs.length; i++) {
      let caret = '<span style="color:#939ba0"><i class="op-icon-sort-down"></i></span>';
      if ( typeof window.tableorderby === 'number' && window.tableorderby === i) {
        caret = window.tabledesc?'<span style="color:#1168a6"><i class="op-icon-sort-down"></i></span>':'<span style="color:#1168a6" ><i class="op-icon-sort-up"></i></span>';
      }
      ths = `${ths}<th onclick="window.listThatTable.orderByth(${i})" data-field="${that.component.attrs[i].attr}">${that.t(that.component.attrs[i].attr)}${caret}</th>`;
    }
    var thop = '';
    if (that.component.options && that.component.options.length > 0) {
      thop = `<th data-field="options">${that.t('Options')}</th>`;
    }
    ths = `<thead><tr>${ths}${thop}</tr></thead>`;
    var trdata = '';
    const start = (that.pagSelected - 1) * 10;
    const end = that.pagSelected * 10 >= data.length ? data.length : that.pagSelected * 10;
    for (let i = start; i < end; i++) {
      let tddata = '';
      let tdoptions = '';
      const rowData = {};
      for (let j = 0; j < that.component.attrs.length; j++) {
        const val = that.getDataFromPath(data[i], that.component.attrs[j].value);
        if (that.component.attrs[j].replaceBooleanValue === true) {
          if (val) {
            tddata = `${tddata}<td>${that.t(that.component.attrs[j].valueTrue)}</td>`;
          }
          else {
            tddata = `${tddata}<td>${that.t(that.component.attrs[j].valueFalse)}</td>`;
          }
        }
        else {
          if (typeof val === 'boolean') {
            if (val) {
              tddata = `${tddata}<td><a style="color: green;text-decoration: none;font-size: medium;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-success-alert"></i></a></td>`;
            }
            else {
              tddata = `${tddata}<td><a style="color: red;text-decoration: none;font-size: medium;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-circle"></i></a></td>`;
            }
          }
          else {
            tddata = `${tddata}<td>${that.getDataFromPath(data[i], that.component.attrs[j].value)}</td>`;
          }
        }
        const pathtemp = that.component.attrs[j].value.split('.');
        const rowDat = {};
        pathtemp.reduce(function(rowDat, path, index) {
          if (index === pathtemp.length-1) {
             rowDat[path] = that.getDataFromPath(data[i], that.component.attrs[j].value);
             return rowDat;
          }
          else {
            return rowDat[path] = {};
          }
        }, rowDat);
        _.defaultsDeep(rowData,rowDat);
      }
      if (that.component.options && that.component.options.length > 0) {
        for (let j = 0; j < that.component.options.length; j++) {
          const icon = that.component.options[j].icon.trim().length > 0 ? that.component.options[j].icon : 'edit';
          const color = that.component.options[j].iconcolor.trim().length > 0 ? that.component.options[j].iconcolor : '#1168A6';
          var hidedisable = that.showhideicons(that, data, i, j);
          let onClickValue = '';
          if (that.component.options[j].onclick && that.component.options[j].onclick.trim().length > 0) {
              onClickValue = that.interpolate(that.component.options[j].onclick, {
              metadata: submission.metadata || {},
              submission: submission,
              data: that.rootValue,
              row: rowData
            });
          }
          if (that.component.options[j].path && that.component.options[j].path.trim().length > 0) {
            let path = this.component.options[j].path.includes('http') ? this.component.options[j].path : window.appbase + this.component.options[j].path;
            path = this.interpolate(path, {
              metadata: submission.metadata || {},
              submission: submission,
              data: this.rootValue,
              row: rowData
            });
            tdoptions = `${tdoptions}<a style="color: ${color};text-decoration: none;font-size: medium;${hidedisable}" href="${path}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
          }
          else if (that.component.options[j].isdelete && that.component.options[j].idPathButton && that.component.options[j].idPathButton.trim().length > 0) {
            const message = (that.component.options[j].deleteMessage && that.component.options[j].deleteMessage.trim().length > 0) ? that.t(that.component.options[j].deleteMessage) : that.t('Do you want to delete this record?');
            tdoptions = `${tdoptions}<button style="padding-inline: 0px;color: ${color};font-size: medium;border:none;background:none;${hidedisable}" onclick="${onClickValue}; deleteRecordFromForm('${window.formId}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}','${that.t('Delete')}','${message}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else if (that.component.options[j].isclone && that.component.options[j].cloneIdentification && that.component.options[j].cloneIdentification.trim().length > 0) {
            const message = (that.component.options[j].cloneMessage && that.component.options[j].cloneMessage.trim().length > 0) ? that.t(that.component.options[j].cloneMessage) : that.t('Enter a new value for the parameter');
            const title = that.t('Clone');
            tdoptions = `${tdoptions}<button  style="padding-inline: 0px;color: ${color};font-size: medium;border:none;background:none;${hidedisable}" onclick="cloneRecordFromForm('${window.formId}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}','${that.component.options[j].cloneIdentification}','${title}','${message}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else if ( typeof that.component.options[j].idPathButton !== 'undefined' && that.component.options[j].idPathButton.trim().length > 0 && that.component.options[j].formCodeButton && that.component.options[j].formCodeButton.trim().length > 0) {
            const url = `${base}/${that.component.options[j].formCodeButton}`;
            const redi = `${url}/${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}`;
            //redirect by event or by url for href
            if (window.redirectBy && window.redirectBy === 'events') {
              tdoptions = `${tdoptions}<a style="color: ${color};text-decoration: none;font-size: medium;${hidedisable}" onclick="${onClickValue};window.listThatTable.emitRedirect('${that.component.options[j].formCodeButton}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
            else {
              tdoptions = `${tdoptions}<a style="color: ${color};text-decoration: none;font-size: medium;${hidedisable}" href="${redi}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
          }
          else if ( typeof that.component.options[j].idPathButton !== 'undefined' && that.component.options[j].idPathButton.trim().length === 0 && that.component.options[j].formCodeButton && that.component.options[j].formCodeButton.trim().length > 0) {
            const url = `${base}/${that.component.options[j].formCodeButton}`;
            const redi = `${url}/`;
            //redirect by event or by url for href
            if (window.redirectBy && window.redirectBy === 'events') {
              tdoptions = `${tdoptions}<a style="color: ${color};text-decoration: none;font-size: medium;${hidedisable}" onclick="${onClickValue};window.listThatTable.emitRedirect('${that.component.options[j].formCodeButton}',null);"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
            else {
              tdoptions = `${tdoptions}<a style="color: ${color};text-decoration: none;font-size: medium;${hidedisable}" href="${redi}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
          }
          else if (that.component.options[j].onclick && that.component.options[j].onclick.trim().length > 0) {
            tdoptions = `${tdoptions}<button style="padding-inline: 0px;color: ${color};font-size: medium;border:none;background:none;${hidedisable}" onclick="${onClickValue}"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else {
            tdoptions = `${tdoptions}<button style="padding-inline: 0px;color: ${color};font-size: medium;border:none;background:none;${hidedisable}" ><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
        }
        trdata = `${trdata}<tr>${tddata}<td class="table-options" style=" width: 1%;white-space: nowrap;">${tdoptions}</td></tr>`;
      }
      else {
        trdata = `${trdata}<tr>${tddata}</tr>`;
      }
    }
    let noDataStyle = ' ';
    if (data.length === 0) {
      trdata = '<tr style="height: 50px;"><span style="text-align:center;right:50%;position:absolute;margin-top:58px;z-index:100"> No Data </span></tr>';
      noDataStyle = ' pointer-events: none; opacity: .45; ';
    }
    let pagination = '';
    const endlimit = Math.ceil(data.length / 10);
    const tpag = ` <span style="padding: 8px;font-size: 11px;"> ${start + 1}-${end} </span><span style="padding: 8px;font-style:italic; font-size: 10px;border-right:1px solid #d7dadc"> ${that.t('of') || 'of'} ${data.length} ${that.t('elements') || 'elements'} </span><span style="padding: 8px;font-style:italic; font-size: 10px;"> ${that.t('Elements per page') || 'Elements per page'} </span><span  style="padding: 8px;font-size: 11px;border-right:1px solid #d7dadc">10</span>`;
    let finish = endlimit;
    const interval = Math.floor(that.pagSelected / 10);
    const init = interval * 10;
    if ((interval * 10) + 10 < endlimit) {
      finish = (interval * 10) + 10;
    }
    for (let k = init; k < finish; k++) {
      pagination = `${pagination}<li class="page-item"><a class="page-link" style="${k === that.pagSelected - 1 ? 'color:rgb(255, 255, 255); background-color: rgb(17, 104, 166)' : 'color:rgb(5,23,36); background-color: rgba(0, 0, 0, 0)'};border: none; border-top-left-radius: 0;  border-bottom-left-radius: 0;  border-top-right-radius: 0;    border-bottom-right-radius: 0;    padding-top: 8px;    padding-bottom: 8px;font-size:11px;" onclick='window.listThatTable.selectPag(${k + 1})'>${k + 1}</a></li>`;
    }
    var result = `<table class="table tablepag">${ths}<tbody>${trdata}</tbody></table><div class="formio-table-footer"  ><div style="display: inherit;">${tpag}<nav aria-label="Page navigation"  style="margin-top:0px;">  <ul class="pagination pagination-sm" style="border-right:1px solid #d7dadc;border-radius: 0;">${pagination}</ul></nav></div><div style="display: inherit;margin-left:auto;"><button  style="max-height: 32px;border-left:1px solid #d7dadc;border-right:1px solid #d7dadc;${noDataStyle}" class="btn" onclick='window.listThatTable.selectPag(${window.listThatTable.pagSelected - 1})'><i  class="op-icon-chevron-left-small" ></i></button></li><button style="max-height: 32px;${noDataStyle}" class="btn" onclick='window.listThatTable.selectPag(${window.listThatTable.pagSelected + 1})'><i  class="op-icon-chevron-right-small"></i></button></div></div>`;
    document.getElementById(`listpag${that.id}`).innerHTML = result;
    // that.parent.refresh();
  }

  selectPag(selection) {
    window.listThatTable.pagSelected = selection;
    if (selection < 1) {
      window.listThatTable.pagSelected = 1;
    }
    else {
      const endlimit = Math.ceil(window.listThatTable.dataforPagination.length / 10);
      if (selection > endlimit) {
        window.listThatTable.pagSelected = endlimit;
      }
    }
    window.listThatTable.renderData(window.listThatTable, window.showformbasetable, false);
  }

  renderContent() {
    const submission = _.get(this.root, 'submission', {});
    window.listThatTable = this;
    delete window.tableorderby;
    window.tabledesc=true;
    this.component.content = `
    <div  class="input-group mb-3" style="margin-left: 4px;">
    <!-- <div  style="background-color: white; padding-left: 8px; margin-top: 8px; margin-left: 0px; position: absolute; z-index: 10;">
       <i class="op-icon-search  bg-white"></i>
    </div> -->
      <input oninput="window.listThatTable.renderData( window.listThatTable,window.showformbasetable,true)" id="inputsearch${this.id}" type="search" class="form-control input-sm input-inline" aria-controls="formsTable" placeholder="${this.t('Search') || 'Search'}" style="height: 24px;max-width:260px;${this.component.hideSearch?'display:none;':''}">
    </div>
    <div id="listpag${this.id}"></div>`;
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
      content: this.content,
      singleTags: this.singleTags,
    });
  }

  render() {
    this.renderContentDatasource();
    return super.render(this.renderContent());
  }

  attach(element) {
    this.loadRefs(element, { html: 'single' });
    return super.attach(element);
  }

  showhideicons(that, data, i, j) {
    var resultHide = null;
    var resultDisabled = null;
    if (that.component.options[j].disabledbutton) {
      for (var x = 0; x < that.component.options[j].disabledbutton.length; x++) {
        const condition = that.component.options[j].disabledbutton[x];
        if (condition.disabledbutton.option === 'disable') {
          const tempDisable = (String(that.getDataFromPath(data[i], condition.disabledbutton.when)) === String(condition.disabledbutton.eq) === condition.disabledbutton.show === true);
          if (condition.disabledbutton.operator === 'and') {
            resultDisabled = resultDisabled === null ? tempDisable : tempDisable && resultDisabled;
          }
          else {
            resultDisabled = resultDisabled === null ? tempDisable : tempDisable || resultDisabled;
          }
        }
        else {
          const tempHide = (String(that.getDataFromPath(data[i], condition.disabledbutton.when)) === String(condition.disabledbutton.eq) === condition.disabledbutton.show === true);
          if (condition.disabledbutton.operator === 'and') {
            resultHide = resultHide === null ? tempHide : tempHide && resultHide;
          }
          else {
            resultHide = resultHide === null ? tempHide : tempHide || resultHide;
          }
        }
      }
      if (resultHide) {
        return ' display:none; ';
      }
      if (resultDisabled) {
        return ' pointer-events: none; opacity: .45; ';
      }
    }
    return '';
  }
}
