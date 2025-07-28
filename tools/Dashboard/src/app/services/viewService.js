(function () {
  'use strict';

  angular.module('dashboardFramework')
    .service('viewService', viewService);

  /** @ngInject */
  function viewService($log, __env, $rootScope, interactionService, gadgetManagerService, httpService) {
    
    var vm = this;

    /*{
      "views" : [
        "name": "view1",
        "desc": "My 1 view",
        "state": {
          "external": {
            
          },
          "dashboard": {
            
          },
          "gadgets": [
           ]
        }
      ]
    }*/
    

    vm.setDashboardAndLoadViewData = function (dashboard, viewName) {
      vm.dashboard = dashboard;
      if (viewName) {
        console.log("Loading " + viewName + " view")
        vm.viewName = viewName
        vm.viewData = vm.dashboard.views.filter(function (view){
          return view.name == viewName
        })
        if (vm.viewData.length == 1) {
          vm.viewData = vm.viewData[0]
        }
      } else {
        console.log("Loading default view")
      }

      if (!vm.dashboard.views) {
        vm.dashboard.views = []
      }
    }

    vm.createOrUpdateView = function (name, desc, externalConfig, persist) {
      var viewState = {
        name: name,
        desc: desc,
        state: {
          external: externalConfig,
          dashboard: vm.dashboard.globalState,
          gadgets: vm.getGadgetsState()
        }
      }

      var currentViewData = vm.dashboard.views.filter(function (view){
        return view.name == name
      })

      if (currentViewData.length == 1) {
        currentViewData[0].desc = viewState.desc;
        currentViewData[0].state.external = viewState.state.externalConfig;
        currentViewData[0].state.dashboard = viewState.state.dashboard;
        currentViewData[0].state.gadgets = viewState.state.gadgets;
      } else {
        vm.dashboard.views.push(viewState)
      }

      if (persist) {
        httpService.createOrUpdateView(viewState)
      }
    }

    /*vm.serializeView = function (view) {
      var viewStateCopy = JSON.parse(JSON.stringify(view));
      viewStateCopy.state.external = JSON.stringify(viewState.state.externalConfig);
      viewStateCopy.state.dashboard = JSON.stringify(viewState.state.dashboard);
      viewStateCopy.state.gadgets = viewState.state.gadgets.map(function(gstate){return JSON.stringify(gsate)});
      return viewStateCopy;
    }

    vm.deserializeView = function (view) {
      var viewStateCopy = JSON.parse(JSON.stringify(view));
      viewStateCopy.state.external = JSON.parse(viewState.state.externalConfig);
      viewStateCopy.state.dashboard = JSON.parse(viewState.state.dashboard);
      viewStateCopy.state.gadgets = viewState.state.gadgets.map(function(gstate){return JSON.parse(gsate)});
      return viewStateCopy;
    }*/

    vm.deleteView = function(viewName, persist) {
      var index = vm.dashboard.views.findIndex(function (view){
        return view.name == name
      })
      if (index !== -1) {
        vm.dashboard.views.splice(index, 1);
      }

      if (persist) {
        httpService.deleteView(viewName)
      }
    }




    vm.getGadgetsState = function () {
      var gadgetsState = []
      var contexts = gadgetManagerService.getGadgetsContext()
      for (var c in contexts) {
        if (contexts[c]) {
          var state = vm.fromContextToState(contexts[c])
          if (state) {
            gadgetsState.push({
              "id": contexts[c].id,
              "state": state
            })
          }
        }
      }
      return gadgetsState
    }

    vm.fromContextToState = function (context) {
      if (!context) {
        return null;
      }
      if (context.vueapp && context.vueapp.onSaveGadgetState) {
        return context.vueapp.onSaveGadgetState()
      } else {
        if (context.onSaveGadgetState) {
          return context.onSaveGadgetState()
        } else {
          return null;
        }
      }
    }

    vm.getGadgetState = function (gadgetId) {
      if (!vm.viewData) {
        return null;
      }
      var gadgetState = vm.viewData.state.gadgets.find(function(gState){return gState.id == gadgetId})
      if (gadgetState) {
        return gadgetState.state;
      } else {
        return null;
      }
    }
    
  };
})();
