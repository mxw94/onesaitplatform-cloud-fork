import Components from '../Components';
import HTMLEditDisplay from './editForm/Title.edit.display';
import HTMLEditLogic from './editForm/Title.edit.logic';

export default function(...extend) {
  return Components.baseEditForm([
    {
      key: 'display',
      components: HTMLEditDisplay,
    },
    {
      key: 'data',
      ignore: true,
    },
    {
      key: 'validation',
      ignore: true,
    },
    {
      key: 'logic',
      components: HTMLEditLogic,
      ignore: true
    },
    {
      key: 'addons',
      ignore: true
    },
    {
      key: 'api',
      ignore: true
    },
    {
      key: 'conditional',
      ignore: true
    },
    {
      key: 'layout',
      ignore: true
    },
  ], ...extend);
}
