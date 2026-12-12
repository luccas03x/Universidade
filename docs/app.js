// Versão web do projeto Universidade.
// O programa original usa Java + MySQL. Aqui o banco é um SQLite rodando no
// navegador (biblioteca sql.js), com a mesma tabela e os mesmos comandos SQL.

const CHAVE_STORAGE = 'universidade-banco';

const ESTRUTURA = `CREATE TABLE aluno (
  id_aluno     INTEGER PRIMARY KEY AUTOINCREMENT,
  nome         VARCHAR(100) NOT NULL,
  ra           BIGINT       NOT NULL UNIQUE,
  telefone     VARCHAR(20),
  naturalidade VARCHAR(100),
  nota         DECIMAL(3,1) CHECK (nota BETWEEN 0 AND 10)
);`;

const DADOS_EXEMPLO = `INSERT INTO aluno (nome, ra, telefone, naturalidade, nota) VALUES
  ('Amanda Souza',     823114507, '(11) 98123-4501', 'Osasco',              2.1),
  ('Carlos Lima',      823114522, '(11) 97456-1290', 'Capão Redondo',       7.6),
  ('Beatriz Ramos',    823114538, '(11) 99310-7782', 'Vila Medeiros',       3.5),
  ('Karla Mendes',     823114541, '(11) 96620-3415', 'Vila Guilherme',      5.7),
  ('Guilherme Rocha',  823114556, '(11) 98877-0943', 'Vila Sabrina',        9.9),
  ('Felipe Nogueira',  823114560, '(12) 99654-2208', 'São José dos Campos', 7.0),
  ('Matheus Belchior', 823114573, '(11) 95543-8861', 'Santana',             8.2);`;

const $ = (id) => document.getElementById(id);

let SQL;
let db;
let confirmandoId = null;

// ---------- banco de dados ----------

function criarBanco() {
  db = new SQL.Database();
  db.run(ESTRUTURA);
  db.run(DADOS_EXEMPLO);
  salvarBanco();
}

function salvarBanco() {
  try {
    const bytes = db.export();
    let texto = '';
    for (let i = 0; i < bytes.length; i += 0x8000) {
      texto += String.fromCharCode.apply(null, bytes.subarray(i, i + 0x8000));
    }
    localStorage.setItem(CHAVE_STORAGE, btoa(texto));
  } catch (e) {
    // sem localStorage (aba anônima, por exemplo): o banco vale só até fechar a página
  }
}

function carregarBanco() {
  try {
    const salvo = localStorage.getItem(CHAVE_STORAGE);
    if (salvo) {
      const texto = atob(salvo);
      const bytes = new Uint8Array(texto.length);
      for (let i = 0; i < texto.length; i++) bytes[i] = texto.charCodeAt(i);
      db = new SQL.Database(bytes);
      return;
    }
  } catch (e) {
    // banco salvo corrompido: começa de novo
  }
  criarBanco();
}

// Mostra o comando com os valores no lugar dos "?", como ele chegaria no banco
function comandoComValores(sql, params) {
  let i = 0;
  return sql.replace(/\?/g, () => {
    const v = params[i++];
    if (v === null || v === undefined) return 'NULL';
    if (typeof v === 'number') return String(v);
    return "'" + String(v).replace(/'/g, "''") + "'";
  });
}

function mostrarUltimo(texto) {
  $('ultimo').hidden = false;
  $('ultimo-sql').textContent = texto;
}

// Igual ao PreparedStatement do Java: comando com "?" e os valores separados
function executar(sql, params = []) {
  mostrarUltimo(comandoComValores(sql, params));
  const stmt = db.prepare(sql);
  try {
    stmt.bind(params);
    const linhas = [];
    while (stmt.step()) linhas.push(stmt.getAsObject());
    return linhas;
  } finally {
    stmt.free();
  }
}

// ---------- abas ----------

function abrirAba(nome) {
  document.querySelectorAll('.abas button').forEach((b) => {
    b.classList.toggle('ativa', b.dataset.aba === nome);
  });
  ['lista', 'form', 'sql'].forEach((a) => {
    $('aba-' + a).hidden = a !== nome;
  });
  if (nome === 'lista') listar();
}

// ---------- listagem ----------

function formatarNota(nota) {
  if (nota === null || nota === undefined || nota === '') return '-';
  return Number(nota).toFixed(1).replace('.', ',');
}

function celula(tr, texto, classe) {
  const td = document.createElement('td');
  td.textContent = texto === null || texto === undefined ? '' : texto;
  if (classe) td.className = classe;
  tr.appendChild(td);
  return td;
}

function botao(texto, acao) {
  const b = document.createElement('button');
  b.type = 'button';
  b.textContent = texto;
  b.addEventListener('click', acao);
  return b;
}

function listar() {
  const corpo = $('linhas');
  corpo.innerHTML = '';
  const busca = $('busca').value.trim();

  let alunos;
  try {
    alunos = busca
      ? executar('SELECT * FROM aluno WHERE nome LIKE ? ORDER BY nome', ['%' + busca + '%'])
      : executar('SELECT * FROM aluno ORDER BY nome');
  } catch (e) {
    const tr = document.createElement('tr');
    tr.className = 'vazio';
    const td = celula(tr, 'Não foi possível ler a tabela aluno (' + e.message + '). ' +
      'Use "Restaurar dados de exemplo" para recriar o banco.');
    td.colSpan = 7;
    corpo.appendChild(tr);
    $('total').textContent = '';
    return;
  }

  if (alunos.length === 0) {
    const tr = document.createElement('tr');
    tr.className = 'vazio';
    celula(tr, busca ? 'Nenhum aluno com "' + busca + '" no nome.' : 'Nenhum aluno cadastrado.').colSpan = 7;
    corpo.appendChild(tr);
  }

  for (const a of alunos) {
    const tr = document.createElement('tr');
    celula(tr, a.id_aluno);
    celula(tr, a.nome);
    celula(tr, a.ra);
    celula(tr, a.telefone);
    celula(tr, a.naturalidade);
    const nota = celula(tr, formatarNota(a.nota), 'num');
    if (a.nota !== null && Number(a.nota) < 6) nota.classList.add('baixa');

    const acoes = celula(tr, '', 'acoes');
    if (confirmandoId === a.id_aluno) {
      tr.className = 'confirmar';
      acoes.append('Apagar? ');
      acoes.appendChild(botao('Sim', () => apagar(a.id_aluno)));
      acoes.appendChild(botao('Não', () => { confirmandoId = null; listar(); }));
    } else {
      acoes.appendChild(botao('Editar', () => editar(a.id_aluno)));
      acoes.appendChild(botao('Apagar', () => { confirmandoId = a.id_aluno; listar(); }));
    }
    corpo.appendChild(tr);
  }

  const n = alunos.length;
  $('total').textContent = n + (n === 1 ? ' aluno' : ' alunos') + '. Notas abaixo de 6 aparecem em vermelho.';
}

function apagar(id) {
  executar('DELETE FROM aluno WHERE id_aluno = ?', [id]);
  salvarBanco();
  confirmandoId = null;
  listar();
}

// ---------- cadastro e edição ----------

const CAMPOS = ['nome', 'ra', 'telefone', 'naturalidade', 'nota'];

function limparFormulario() {
  $('id_aluno').value = '';
  CAMPOS.forEach((c) => {
    $(c).value = '';
    $(c).classList.remove('invalido');
  });
  $('form-msg').innerHTML = '';
  $('form-titulo').textContent = 'Cadastrar aluno';
  $('salvar').textContent = 'Cadastrar';
}

function editar(id) {
  const [a] = executar('SELECT * FROM aluno WHERE id_aluno = ?', [id]);
  if (!a) return;
  limparFormulario();
  $('id_aluno').value = a.id_aluno;
  $('nome').value = a.nome;
  $('ra').value = a.ra;
  $('telefone').value = a.telefone || '';
  $('naturalidade').value = a.naturalidade || '';
  $('nota').value = a.nota === null ? '' : formatarNota(a.nota);
  $('form-titulo').textContent = 'Atualizar aluno (ID ' + a.id_aluno + ')';
  $('salvar').textContent = 'Salvar alterações';
  abrirAba('form');
  $('nome').focus();
}

function mensagem(alvo, tipo, texto, lista) {
  const div = document.createElement('div');
  div.className = 'msg ' + tipo;
  div.textContent = texto;
  if (lista && lista.length) {
    const ul = document.createElement('ul');
    lista.forEach((item) => {
      const li = document.createElement('li');
      li.textContent = item;
      ul.appendChild(li);
    });
    div.appendChild(ul);
  }
  $(alvo).innerHTML = '';
  $(alvo).appendChild(div);
}

function ler(c) {
  const v = $(c).value.trim();
  return v === '' ? null : v;
}

function salvarFormulario(evento) {
  evento.preventDefault();
  CAMPOS.forEach((c) => $(c).classList.remove('invalido'));
  const erros = [];
  const marcar = (campo, texto) => {
    $(campo).classList.add('invalido');
    erros.push(texto);
  };

  const nome = ler('nome');
  if (!nome) marcar('nome', 'O nome é obrigatório.');

  const raTexto = ler('ra');
  let ra = null;
  if (!raTexto) marcar('ra', 'O RA é obrigatório.');
  else if (!/^\d+$/.test(raTexto) || Number(raTexto) <= 0) marcar('ra', 'O RA precisa ter só números.');
  else ra = Number(raTexto);

  const notaTexto = ler('nota');
  let nota = null;
  if (notaTexto) {
    nota = Number(notaTexto.replace(',', '.'));
    if (!/^\d+([.,]\d+)?$/.test(notaTexto) || nota < 0 || nota > 10) {
      marcar('nota', 'A nota precisa ser um número de 0 a 10, como 7,5.');
    } else {
      nota = Math.round(nota * 10) / 10;
    }
  }

  if (erros.length) {
    mensagem('form-msg', 'erro', 'Confira os campos:', erros);
    return;
  }

  const id = ler('id_aluno');
  const valores = [nome, ra, ler('telefone'), ler('naturalidade'), nota];
  try {
    if (id) {
      executar('UPDATE aluno SET nome = ?, ra = ?, telefone = ?, naturalidade = ?, nota = ? WHERE id_aluno = ?',
        [...valores, Number(id)]);
    } else {
      executar('INSERT INTO aluno (nome, ra, telefone, naturalidade, nota) VALUES (?, ?, ?, ?, ?)', valores);
    }
  } catch (e) {
    if (/UNIQUE/i.test(e.message)) {
      marcar('ra', 'Já existe um aluno com esse RA.');
      mensagem('form-msg', 'erro', 'Não foi possível salvar:', erros);
    } else {
      mensagem('form-msg', 'erro', 'Erro no banco de dados: ' + e.message);
    }
    return;
  }

  const novoId = id || db.exec('SELECT last_insert_rowid()')[0].values[0][0];
  salvarBanco();
  limparFormulario();
  mensagem('form-msg', 'ok', id ? 'Dados de ' + nome + ' atualizados.' : 'Aluno cadastrado com o ID ' + novoId + '.');
}

// ---------- consulta SQL livre ----------

function tabelaResultado(resultado) {
  const table = document.createElement('table');
  const thead = document.createElement('tr');
  resultado.columns.forEach((c) => {
    const th = document.createElement('th');
    th.textContent = c;
    thead.appendChild(th);
  });
  table.appendChild(thead);
  resultado.values.forEach((linha) => {
    const tr = document.createElement('tr');
    linha.forEach((v) => celula(tr, v === null ? 'NULL' : v));
    table.appendChild(tr);
  });
  return table;
}

function executarConsulta() {
  const texto = $('consulta').value.trim();
  $('sql-resultado').innerHTML = '';
  if (!texto) return;
  mostrarUltimo(texto);
  try {
    const resultados = db.exec(texto);
    const alteradas = db.getRowsModified();
    salvarBanco();
    if (resultados.length) {
      const ultimo = resultados[resultados.length - 1];
      const n = ultimo.values.length;
      mensagem('sql-msg', 'ok', n + (n === 1 ? ' linha retornada.' : ' linhas retornadas.'));
      $('sql-resultado').appendChild(tabelaResultado(ultimo));
    } else {
      mensagem('sql-msg', 'ok', 'Comando executado. ' + alteradas +
        (alteradas === 1 ? ' linha alterada.' : ' linhas alteradas.'));
    }
  } catch (e) {
    mensagem('sql-msg', 'erro', 'Erro: ' + e.message);
  }
}

// ---------- início ----------

function restaurar() {
  if (db) db.close();
  criarBanco();
  confirmandoId = null;
  $('busca').value = '';
  limparFormulario();
  $('sql-msg').innerHTML = '';
  $('sql-resultado').innerHTML = '';
  abrirAba('lista');
  mostrarUltimo(ESTRUTURA + '\n\n' + DADOS_EXEMPLO);
}

function iniciar() {
  document.querySelectorAll('.abas button').forEach((b) => {
    b.addEventListener('click', () => {
      if (b.dataset.aba === 'form') limparFormulario();
      abrirAba(b.dataset.aba);
    });
  });
  document.querySelectorAll('[data-exemplo]').forEach((b) => {
    b.addEventListener('click', () => {
      $('consulta').value = b.dataset.exemplo;
      $('consulta').focus();
    });
  });
  $('busca').addEventListener('input', () => { confirmandoId = null; listar(); });
  $('form').addEventListener('submit', salvarFormulario);
  $('cancelar').addEventListener('click', () => { limparFormulario(); abrirAba('lista'); });
  $('executar').addEventListener('click', executarConsulta);
  $('consulta').addEventListener('keydown', (e) => {
    if (e.key === 'Enter' && (e.ctrlKey || e.metaKey)) executarConsulta();
  });
  $('restaurar').addEventListener('click', restaurar);

  $('estrutura').textContent = ESTRUTURA;
  $('consulta').value = 'SELECT nome, nota FROM aluno WHERE nota >= 6 ORDER BY nota DESC;';

  initSqlJs({ locateFile: (arquivo) => 'lib/' + arquivo })
    .then((modulo) => {
      SQL = modulo;
      carregarBanco();
      $('carregando').hidden = true;
      abrirAba('lista');
    })
    .catch((e) => {
      $('carregando').textContent = 'Não foi possível carregar o banco de dados: ' + e.message;
    });
}

iniciar();
