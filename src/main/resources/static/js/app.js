import { go } from './shared/roteador.js';
import { iniciarMenu } from './shared/menu.js';
import './modules/cadastro/controller.js';

iniciarMenu();
go('explore');
