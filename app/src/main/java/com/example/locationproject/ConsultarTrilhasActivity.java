package com.example.locationproject;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;

/**
 * Tela "Consultar Trilhas": lista as trilhas registradas e permite consultar (ver no mapa),
 * editar o nome e apagar (uma trilha, um intervalo de datas ou todas).
 */
public class ConsultarTrilhasActivity extends AppCompatActivity {

    private TrilhasDB trilhadb;
    private final ArrayList<Trilha> trilhas = new ArrayList<>();
    private TrilhaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultar_trilhas);

        trilhadb = new TrilhasDB(this);

        ListView lista = findViewById(R.id.listaTrilhas);
        lista.setEmptyView(findViewById(R.id.textVazio));
        adapter = new TrilhaAdapter();
        lista.setAdapter(adapter);

        // Ao tocar em uma trilha, mostra as opções (consultar, editar, apagar)
        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                mostrarOpcoes(trilhas.get(position));
            }
        });

        Button apagarIntervalo = findViewById(R.id.btnApagarIntervalo);
        apagarIntervalo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                escolherIntervalo();
            }
        });

        Button apagarTodas = findViewById(R.id.btnApagarTodas);
        apagarTodas.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                confirmarApagarTodas();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarTrilhas();
    }

    /** Recarrega a lista a partir do banco de dados. */
    private void carregarTrilhas() {
        trilhas.clear();
        trilhas.addAll(trilhadb.listarTrilhas());
        adapter.notifyDataSetChanged();
    }

    private void mostrarOpcoes(final Trilha trilha) {
        String[] opcoes = {"Consultar trilha", "Editar nome", "Apagar trilha"};
        new AlertDialog.Builder(this)
                .setTitle(trilha.getNome())
                .setItems(opcoes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            consultar(trilha);
                        } else if (which == 1) {
                            editarNome(trilha);
                        } else {
                            confirmarApagar(trilha);
                        }
                    }
                })
                .show();
    }

    // -------------------------------------------------------------- Consultar

    private void consultar(Trilha trilha) {
        Intent i = new Intent(getApplicationContext(), VisualizarTrilhaActivity.class);
        i.putExtra(VisualizarTrilhaActivity.EXTRA_TRILHA_ID, trilha.getId());
        startActivity(i);
    }

    // ----------------------------------------------------------------- Editar

    private void editarNome(final Trilha trilha) {
        final EditText campoNome = new EditText(this);
        campoNome.setText(trilha.getNome());
        campoNome.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this)
                .setTitle("Editar nome")
                .setView(campoNome)
                .setPositiveButton("Salvar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nome = campoNome.getText().toString().trim();
                        if (nome.isEmpty()) {
                            Toast.makeText(ConsultarTrilhasActivity.this,
                                    "O nome não pode ficar vazio", Toast.LENGTH_SHORT).show();
                        } else {
                            trilhadb.renomearTrilha(trilha.getId(), nome);
                            carregarTrilhas();
                        }
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ----------------------------------------------------------------- Apagar

    private void confirmarApagar(final Trilha trilha) {
        new AlertDialog.Builder(this)
                .setTitle("Apagar trilha")
                .setMessage("Apagar a trilha \"" + trilha.getNome() + "\"?")
                .setPositiveButton("Apagar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        trilhadb.apagarTrilha(trilha.getId());
                        carregarTrilhas();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarApagarTodas() {
        if (trilhas.isEmpty()) {
            Toast.makeText(this, "Não há trilhas para apagar", Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Apagar todas")
                .setMessage("Apagar TODAS as trilhas registradas? Isso não pode ser desfeito.")
                .setPositiveButton("Apagar tudo", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        trilhadb.apagarTrilha();
                        carregarTrilhas();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Passo 1 do apagar por intervalo: escolhe a data inicial. */
    private void escolherIntervalo() {
        Calendar hoje = Calendar.getInstance();
        DatePickerDialog dialogo = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int ano, int mes, int dia) {
                        // Início do dia escolhido (00:00:00)
                        Calendar inicio = Calendar.getInstance();
                        inicio.set(ano, mes, dia, 0, 0, 0);
                        inicio.set(Calendar.MILLISECOND, 0);
                        escolherDataFinal(inicio);
                    }
                }, hoje.get(Calendar.YEAR), hoje.get(Calendar.MONTH),
                hoje.get(Calendar.DAY_OF_MONTH));
        dialogo.setTitle("Data inicial");
        dialogo.show();
    }

    /** Passo 2 do apagar por intervalo: escolhe a data final. */
    private void escolherDataFinal(final Calendar inicio) {
        DatePickerDialog dialogo = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int ano, int mes, int dia) {
                        // Fim do dia escolhido (23:59:59)
                        Calendar fim = Calendar.getInstance();
                        fim.set(ano, mes, dia, 23, 59, 59);
                        fim.set(Calendar.MILLISECOND, 999);
                        if (fim.before(inicio)) {
                            Toast.makeText(ConsultarTrilhasActivity.this,
                                    "A data final deve ser depois da inicial",
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            confirmarApagarIntervalo(inicio, fim);
                        }
                    }
                }, inicio.get(Calendar.YEAR), inicio.get(Calendar.MONTH),
                inicio.get(Calendar.DAY_OF_MONTH));
        dialogo.setTitle("Data final");
        dialogo.show();
    }

    private void confirmarApagarIntervalo(final Calendar inicio, final Calendar fim) {
        new AlertDialog.Builder(this)
                .setTitle("Apagar por intervalo")
                .setMessage("Apagar as trilhas iniciadas entre "
                        + Formato.data(inicio.getTimeInMillis()) + " e "
                        + Formato.data(fim.getTimeInMillis()) + "?")
                .setPositiveButton("Apagar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int apagadas = trilhadb.apagarTrilhasPorIntervalo(
                                inicio.getTimeInMillis(), fim.getTimeInMillis());
                        Toast.makeText(ConsultarTrilhasActivity.this,
                                apagadas + " trilha(s) apagada(s)", Toast.LENGTH_SHORT).show();
                        carregarTrilhas();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        trilhadb.close();
    }

    /** Adaptador que mostra nome, data, distância e duração de cada trilha. */
    private class TrilhaAdapter extends ArrayAdapter<Trilha> {

        TrilhaAdapter() {
            super(ConsultarTrilhasActivity.this, 0, trilhas);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext())
                        .inflate(R.layout.item_trilha, parent, false);
            }
            Trilha trilha = getItem(position);
            TextView nome = convertView.findViewById(R.id.textNomeTrilha);
            TextView detalhes = convertView.findViewById(R.id.textDetalhesTrilha);
            nome.setText(trilha.getNome());
            detalhes.setText(Formato.dataHoraCurta(trilha.getInicio())
                    + "  •  " + Formato.distancia(trilha.getDistancia())
                    + "  •  " + Formato.duracao(trilha.getDuracao()));
            return convertView;
        }
    }
}
