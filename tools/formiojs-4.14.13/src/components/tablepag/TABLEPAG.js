import Component from '../_classes/component/Component';
import { GlobalFormio as Formio } from '../../Formio';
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
      urlSchemaParams:[],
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
    if (!that.recpp) {
      that.recpp=10;
    }
    var base = window.showformbase;
    if (this.component.typedatasource !== 'url') {
      var filters = [];
      const numbersTypes = ['number', 'long', 'integer'];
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
            if (this.component.filters[i].dsParamDatasource.type && this.component.filters[i].dsParamDatasource.type.toLowerCase() === 'string') {
              value = `'${value}'`;
            }
            else if (this.component.filters[i].dsParamDatasource.type && numbersTypes.includes(this.component.filters[i].dsParamDatasource.type.toLowerCase())) {
              value = Number(value);
            }
          }
          else {
            field = this.component.filters[i].dsParamEntity.name;
            if (this.component.filters[i].dsParamEntity.type && this.component.filters[i].dsParamEntity.type.toLowerCase() === 'string') {
              value = `'${value}'`;
            }
            else if (this.component.filters[i].dsParamEntity.type && numbersTypes.includes(this.component.filters[i].dsParamEntity.type.toLowerCase())) {
              value = Number(value);
            }
          }
          const filter = { 'field': field, 'op': this.component.filters[i].filterOperator, 'exp': value };
          filters.push(filter);
        }
      }
      var params = [];
      if (this.component.dsParameters && this.component.typedatasource === 'datasource') {
        for (let i = 0; i < this.component.dsParameters.length; i++) {
          const field = this.component.dsParameters[i].param;
          const value = this.component.dsParameters[i].value ? this.interpolateWithoutTranslate(this.component.dsParameters[i].value, {
            metadata: submission.metadata || {},
            submission: submission,
            data: this.rootValue,
            row: this.data
          }) : '';
          const param = { 'field': field, 'value': value };
          params.push(param);
        }
      }
      window.from(datasource, this.component.typedatasource).where(filters).param(params).exec().then(function(data) {
        that.datasourceData = data;
        if (data && data.error && data.error==='true') {
          console.log('table pag : data error');
          that.datasourceData = [];
        }
        that.renderData(that, base, false);
      });
    }
    else {
      const submission = _.get(this.root, 'submission', {});
      // Set ignoreCache if it is
      const options = {};
      options.ignoreCache = true;
      // Create the headers object.
      const headers = new Formio.Headers();
      // Add custom headers to the url.
      if (this.component && this.component.headers) {
        try {
          _.each(this.component.headers, (header) => {
            if (header.key) {
              headers.set(header.key, this.interpolate(header.value));
            }
          });
        }
        catch (err) {
          console.warn(err.message);
        }
      }
      // Make the request.
      options.header = headers;
      // Ensure we have a method and remove any body if method is get
      const url = this.component.url ? this.interpolate(this.component.url, {
        metadata: submission.metadata || {},
        submission: submission,
        data: this.rootValue,
        row: this.data
      }) : '';
      Formio.makeRequest(this.options.formio, 'select', url, 'GET', null, options)
        .then((response) => {
          if (response && response.length > 0) {
            const keys = Object.keys(response[0]);
            that.component.urlSchemaParams = keys.map((key) => ({ attr: key, value: key }));
          }
          that.datasourceData = response;
          that.renderData(that, base, false);
        })
        .catch((err) => {
          console.log(err);
          that.datasourceData = [];
          that.renderData(that, base, false);
        });
    }
  }
  emitRedirect(formcod, oid) {
    var message = { formcode: formcod, dataoid: oid };
    this.emit('redirect', message);
  }

  orderByth(orderBy,id) {
    window.formtables[id].renderData(window.formtables[id], window.showformbase, true, orderBy);
  }

  renderData(that, base, isSearch, orderBy) {
    var inputSearch = document.getElementById(`inputsearch${this.id}`).value;
    var data;
    const submission = _.get(this.root, 'submission', {});
    if (inputSearch && inputSearch.trim().length > 0) {
      data = that.datasourceData.filter(element => {
        if (element) {
          return JSON.stringify(element).toLowerCase().indexOf(inputSearch.toLowerCase()) >= 0;
        }
        else {
          return false;
        }
      });
    }
    else {
      data = that.datasourceData;
    }
    that.dataforPagination = data;
    if (isSearch) {
      that.pagSelected = 1;
    }
    if (typeof orderBy === 'number' ) {
      if (typeof window.formtables[that.id].orderBy !== 'number' ) {
        window.formtables[that.id].orderBy = orderBy;
        window.formtables[that.id].desc = true;
      }
      else {
        if (window.formtables[that.id].orderBy === orderBy) {
          window.formtables[that.id].desc = !window.formtables[that.id].desc;
          window.formtables[that.id].orderBy = orderBy;
        }
        else {
          window.formtables[that.id].desc = true;
          window.formtables[that.id].orderBy = orderBy;
        }
      }
    }
    //order data
     if (typeof window.formtables[that.id].orderBy === 'number') {
      if (!window.formtables[that.id].desc) {
        data = _.sortBy(data,[(o)=>that.getDataFromPath(o, that.component.attrs[window.formtables[that.id].orderBy].value)]);
      }
      else {
        data = _.sortBy(data,[(o)=>that.getDataFromPath(o, that.component.attrs[window.formtables[that.id].orderBy].value)]).reverse();
      }
     }
    var ths = '';
    for (let i = 0; i < that.component.attrs.length; i++) {
      if (!that.component.attrs[i].initiallyHiddenBooleanValue) {
        let caret = '<span style="color:#939ba0"><i class="op-icon-sort-down"></i></span>';
        if ( typeof window.formtables[that.id].orderBy === 'number' && window.formtables[that.id].orderBy === i) {
          caret = window.formtables[that.id].desc?'<span style="color:#1168a6"><i class="op-icon-sort-down"></i></span>':'<span style="color:#1168a6" ><i class="op-icon-sort-up"></i></span>';
        }
        ths = `${ths}<th onclick="window.formtables['${that.id}'].orderByth(${i},'${that.id}')" data-field="${that.component.attrs[i].attr}">${that.t(that.component.attrs[i].attr)}${caret}</th>`;
      }
    }
    var thop = '';
    if (that.component.options && that.component.options.length > 0) {
      thop = `<th data-field="options">${that.t('Options')}</th>`;
    }
    ths = `<thead><tr>${ths}${thop}</tr></thead>`;
    var trdata = '';
    const start = (that.pagSelected - 1) * that.recpp;
    const end = that.pagSelected * that.recpp >= data.length ? data.length : that.pagSelected * that.recpp;
    for (let i = start; i < end; i++) {
      let tddata = '';
      let tdoptions = '';
      const rowData = {};
      for (let j = 0; j < that.component.attrs.length; j++) {
        if (!that.component.attrs[j].initiallyHiddenBooleanValue) {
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
              let dataValue = that.getDataFromPath(data[i], that.component.attrs[j].value);
              if (dataValue && that.component.attrs[j].maxTextLength && that.component.attrs[j].maxTextLength>0) {
                dataValue = `<td data-title="${dataValue}" >${dataValue.substring(0, that.component.attrs[j].maxTextLength)}...</td>`;
                tddata = `${tddata}${dataValue}`;
              }
              else {
                tddata = `${tddata}<td>${dataValue}</td>`;
              }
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
      }
      if (that.component.options && that.component.options.length > 0) {
        for (let j = 0; j < that.component.options.length; j++) {
          const icon = that.component.options[j].icon.trim().length > 0 ? that.component.options[j].icon : 'edit';
          const color = that.component.options[j].iconcolor.trim().length > 0 ? that.component.options[j].iconcolor : '#1168A6';
          const tooltip = (that.component.options[j].icontooltip && that.component.options[j].icontooltip.trim().length > 0) ? ` data-title="${that.t(that.component.options[j].icontooltip)}" `  : '';
          var hidedisable = that.showhideicons(that, data, i, j);
          let onClickValue = '';
          if (that.component.options[j].onclick && that.component.options[j].onclick.trim().length > 0) {
              onClickValue = that.interpolate(that.component.options[j].onclick, {
              metadata: submission.metadata || {},
              submission: submission,
              data: that.rootValue,
              row: data[i]
            });
          }
          if (that.component.options[j].path && that.component.options[j].path.trim().length > 0) {
            let path = this.component.options[j].path.includes('http') ? this.component.options[j].path : window.appbase + this.component.options[j].path;
            path = this.interpolate(path, {
              metadata: submission.metadata || {},
              submission: submission,
              data: this.rootValue,
              row: data[i]
            });
            tdoptions = `${tdoptions}<a ${tooltip} style="color: ${color};cursor: pointer; text-decoration: none;font-size: medium;${hidedisable}" href="${path}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
          }
          else if (that.component.options[j].isdelete && that.component.options[j].idPathButton && that.component.options[j].idPathButton.trim().length > 0) {
            const message = (that.component.options[j].deleteMessage && that.component.options[j].deleteMessage.trim().length > 0) ? that.t(that.component.options[j].deleteMessage) : that.t('Do you want to delete this record?');
            const formDelete = (that.component.options[j].formCodeDeleteButton && that.component.options[j].formCodeDeleteButton.trim().length > 0) ? that.component.options[j].formCodeDeleteButton : window.formId;
            tdoptions = `${tdoptions}<button ${tooltip} style="padding-inline: 0px;color: ${color}; cursor: pointer;font-size: medium;border:none;background:none;${hidedisable}" onclick="${onClickValue}; deleteRecordFromForm('${formDelete}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}','${that.t('Delete')}','${message}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else if (that.component.options[j].isclone && that.component.options[j].cloneIdentification && that.component.options[j].cloneIdentification.trim().length > 0) {
            const message = (that.component.options[j].cloneMessage && that.component.options[j].cloneMessage.trim().length > 0) ? that.t(that.component.options[j].cloneMessage) : that.t('Enter a new value for the parameter');
            const title = that.t('Clone');
            tdoptions = `${tdoptions}<button ${tooltip} style="padding-inline: 0px;color: ${color};cursor: pointer;font-size: medium;border:none;background:none;${hidedisable}" onclick="cloneRecordFromForm('${window.formId}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}','${that.component.options[j].cloneIdentification}','${title}','${message}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else if ( typeof that.component.options[j].idPathButton !== 'undefined' && that.component.options[j].idPathButton.trim().length > 0 && that.component.options[j].formCodeButton && that.component.options[j].formCodeButton.trim().length > 0) {
            const url = `${base}/${that.component.options[j].formCodeButton}`;
            const redi = `${url}/${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}`;
            //redirect by event or by url for href
            if (window.redirectBy && window.redirectBy === 'events') {
              tdoptions = `${tdoptions}<a ${tooltip} style="color: ${color};text-decoration: none;cursor: pointer;font-size: medium;${hidedisable}" onclick="${onClickValue};window.formtables['${that.id}'].emitRedirect('${that.component.options[j].formCodeButton}','${that.getDataFromPath(data[i], that.component.options[j].idPathButton)}');"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
            else {
              tdoptions = `${tdoptions}<a ${tooltip} style="color: ${color};text-decoration: none;cursor: pointer;font-size: medium;${hidedisable}" href="${redi}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
          }
          else if ( typeof that.component.options[j].idPathButton !== 'undefined' && that.component.options[j].idPathButton.trim().length === 0 && that.component.options[j].formCodeButton && that.component.options[j].formCodeButton.trim().length > 0) {
            const url = `${base}/${that.component.options[j].formCodeButton}`;
            const redi = `${url}/`;
            //redirect by event or by url for href
            if (window.redirectBy && window.redirectBy === 'events') {
              tdoptions = `${tdoptions}<a ${tooltip} style="color: ${color};text-decoration: none;cursor: pointer;font-size: medium;${hidedisable}" onclick="${onClickValue};window.formtables['${that.id}'].emitRedirect('${that.component.options[j].formCodeButton}',null);"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
            else {
              tdoptions = `${tdoptions}<a ${tooltip} style="color: ${color};text-decoration: none;cursor: pointer;font-size: medium;${hidedisable}" href="${redi}" onclick="${onClickValue};return true;"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></a>`;
            }
          }
          else if (that.component.options[j].onclick && that.component.options[j].onclick.trim().length > 0) {
            tdoptions = `${tdoptions}<button ${tooltip} style="padding-inline: 0px;color: ${color};cursor: pointer;font-size: medium;border:none;background:none;${hidedisable}" onclick="${onClickValue}"><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
          }
          else {
            tdoptions = `${tdoptions}<button ${tooltip} style="padding-inline: 0px;color: ${color};cursor: pointer;font-size: medium;border:none;background:none;${hidedisable}" ><i style="padding-left: 10px; padding-right: 10px;" class="op-icon-${icon}"></i></button>`;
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
    const selectorPag =` <select class="regbypage-footer-tablepag" onchange="window.formtables['${that.id}'].changeLimitPage(this.value,'${that.id}')">
                          <option value="10" ${that.recpp==='10'?'selected':''}>10</option>
                          <option value="25" ${that.recpp==='25'?'selected':''}>25</option>
                          <option value="50" ${that.recpp==='50'?'selected':''}>50</option>
                          <option value="100" ${that.recpp==='100'?'selected':''}>100</option>
                      </select>`;
    let pagination = '';
    const endlimit = Math.ceil(data.length / that.recpp);
    const tpag = ` <span style="padding: 8px;font-size: 11px;"> ${start + 1}-${end} </span><span style="padding: 8px;font-style:italic; font-size: 10px;border-right:1px solid #d7dadc"> ${that.t('of') || 'of'} ${data.length} ${that.t('elements') || 'elements'} </span><span style="padding: 8px;font-style:italic; font-size: 10px;"> ${that.t('Elements per page') || 'Elements per page'} </span> ${selectorPag} `;
    let finish = endlimit;
    const interval = Math.floor((that.pagSelected-0.01) / that.recpp);
    const init = interval * that.recpp;
    if ((interval * that.recpp) + that.recpp < endlimit) {
      finish = (interval * that.recpp) + that.recpp;
    }
    for (let k = init; k < finish; k++) {
      pagination = `${pagination}<li class="page-item"><a class="page-link" style="${k === that.pagSelected - 1 ? 'color:rgb(255, 255, 255); background-color: rgb(17, 104, 166)' : 'color:rgb(5,23,36); background-color: rgba(0, 0, 0, 0)'};border: none; border-top-left-radius: 0;  border-bottom-left-radius: 0;  border-top-right-radius: 0;    border-bottom-right-radius: 0;    padding-top: 8px;    padding-bottom: 8px;font-size:11px;" onclick="window.formtables['${that.id}'].selectPag(${k + 1},'${that.id}')">${k + 1}</a></li>`;
    }
    var result = `<table class="table tablepag">${ths}<tbody>${trdata}</tbody></table><div class="formio-table-footer"  ><div style="display: inherit;">${tpag}<nav aria-label="Page navigation"  style="margin-top:0px;">  <ul class="pagination pagination-sm" style="border-right:1px solid #d7dadc;border-radius: 0;">${pagination}</ul></nav></div><div style="display: inherit;margin-left:auto;"><button  style="max-height: 32px;border-left:1px solid #d7dadc;border-right:1px solid #d7dadc;${noDataStyle}" class="btn" onclick="window.formtables['${that.id}'].selectPag(window.formtables['${that.id}'].pagSelected - 1,'${that.id}')"><i  class="op-icon-chevron-left-small" ></i></button></li><button style="max-height: 32px;${noDataStyle}" class="btn" onclick="window.formtables['${that.id}'].selectPag(window.formtables['${that.id}'].pagSelected + 1,'${that.id}')"><i  class="op-icon-chevron-right-small"></i></button></div></div>`;
    document.getElementById(`listpag${that.id}`).innerHTML = result;
    // that.parent.refresh( );
  }
  changeLimitPage(limit,id) {
    window.formtables[id].recpp = limit;
    window.formtables[id].pagSelected = 1;
    window.formtables[id].renderData(window.formtables[id], window.showformbase, false);
  }

  selectPag(selection,id) {
    window.formtables[id].pagSelected = selection;
    if (selection < 1) {
      window.formtables[id].pagSelected = 1;
    }
    else {
      const endlimit = Math.ceil(window.formtables[id].dataforPagination.length /  window.formtables[id].recpp);
      if (selection > endlimit) {
        window.formtables[id].pagSelected = endlimit;
      }
    }
    window.formtables[id].renderData(window.formtables[id], window.showformbase, false);
  }

  renderContent() {
    const submission = _.get(this.root, 'submission', {});
    if (!window.formtables) {
      window.formtables={};
    }
    window.formtables[this.id] = this;
    delete window.formtables[this.id].orderBy;
    window.formtables[this.id].desc=true;
    var columns ='';
    if (this.component.attrs && this.component.attrs.length>0) {
      for (var i = 0;i<this.component.attrs.length;i++ ) {
        columns= `${columns} <input type="checkbox" onchange="window.formtables['${this.id}'].showhidecolumn(window.formtables['${this.id}'],${i},this.checked)" ${!window.formtables[this.id].component.attrs[i].initiallyHiddenBooleanValue?'checked':''}> <label> ${this.t(this.component.attrs[i].attr)}</label><br>`;
      }
    }
    this.component.content = `
    <div id="tableDropdown${this.id}" style="position: absolute; z-index: 500; right: 100px; margin-top: -30px; background: white; padding: 20px; display:none; box-shadow: 0 2px 6px rgba(0,0,0,0.2); border-radius: 10px; border-top-left-radius: 10px; border-top-right-radius: 10px; border-bottom-right-radius: 10px; border-bottom-left-radius: 10px;"> 
        <button class="btn btn-light" style=" position: absolute; top: 0; right: 0; padding: 4px; margin: 8px; background: white !important; color: black !important;" onclick="window.formtables['${this.id}'].showhidedropdown('${this.id}')"><i class="op-icon-close  bg-white" style="font-size:x-small;"></i></button>
        ${columns}
        </div>
    </div>
    <div  class="input-group mb-3" style="margin-left: 0px;">
      <input oninput="window.formtables['${this.id}'].renderData( window.formtables['${this.id}'],window.showformbase,true)" id="inputsearch${this.id}" type="search" class="form-control input-sm input-inline" aria-controls="formsTable" placeholder="${this.t('Search') || 'Search'}" style="height: 24px;max-width:260px;${this.component.hideSearch?'display:none;':''}">
      <div class="div-manage-columns">
        <button data-toggle="tooltip" title="${this.t('Manage Columns')}" class="btn btn-secondary manage-columns" onclick="window.formtables['${this.id}'].showhidedropdown('${this.id}')"><i class="op-icon-list" style="font-size:x-small;"></i></button>    
      </div>
    </div>
    <div id="listpag${this.id}" class ="listpagform"  style="width:auto"></div>`;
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
  showhidedropdown(id) {
    var element = document.getElementById(`tableDropdown${id}`);
    if (element.style.display === 'none') {
      element.style.display = 'block';
    }
    else {
      element.style.display = 'none';
    }
  }

  showhidecolumn(that,index,newValue) {
    that.component.attrs[index].initiallyHiddenBooleanValue = !newValue;
    that.renderData( that,window.showformbase,true);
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
