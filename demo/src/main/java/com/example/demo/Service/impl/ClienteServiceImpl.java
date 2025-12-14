package com.example.demo.Service.impl;

import com.example.demo.Model.Cliente;
import com.example.demo.Model.Endereco;
import com.example.demo.Repository.ClienteRepository;
import com.example.demo.Repository.EnderecoRepository;
import com.example.demo.Service.ClienteService;
import com.example.demo.Service.ViaCepService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;
    @Autowired
    private EnderecoRepository enderecoRepository;
    @Autowired
    private ViaCepService viaCepService;



    @Override
    public Iterable<Cliente> buscarTodos() {
        return clienteRepository.findAll();
    }

    @Override
    public Cliente buscarPorId(Long id) {
        Optional<Cliente> cliente = clienteRepository.findById(id);
        return cliente.get();
    }

    @Override
    public void inserir(Cliente cliente) {
        salvarClienteComCep(cliente);
    }

    @Override
    public void atualizar(Long id, Cliente cliente) {
        Optional<Cliente> clienteBd = clienteRepository.findById(id);
        if (clienteBd.isPresent()) {
            salvarClienteComCep(cliente);
        }
    }

    @Override
    public void deletar(Long id) {
        clienteRepository.deleteById(id);
    }

    private void salvarClienteComCep(Cliente cliente) {
        if (cliente.getEndereco() == null) {
            throw new RuntimeException("Erro: O objeto 'endereco' é obrigatório no JSON.");
        }
        if (cliente.getEndereco().getCep() == null) {
            throw new RuntimeException("Erro: O campo 'cep' é obrigatório dentro de endereço.");
        }

        String cep = cliente.getEndereco().getCep();
        
        Endereco endereco = enderecoRepository.findById(cep).orElseGet(() -> {
            Endereco novoEndereco = viaCepService.consultarCep(cep);
            
            if (novoEndereco == null || novoEndereco.getCep() == null) {
                throw new RuntimeException("CEP não encontrado na base do ViaCEP.");
            }
            
            enderecoRepository.save(novoEndereco);
            return novoEndereco;
        });
        
        cliente.setEndereco(endereco);
        clienteRepository.save(cliente);
    }
}