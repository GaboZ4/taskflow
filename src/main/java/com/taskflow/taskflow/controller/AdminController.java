package com.taskflow.taskflow.controller;

import com.taskflow.taskflow.model.Categoria;
import com.taskflow.taskflow.model.Tarea;
import com.taskflow.taskflow.model.Usuario;
import com.taskflow.taskflow.repository.CategoriaRepository;
import com.taskflow.taskflow.repository.TareaRepository; // Asegúrate de tener este repositorio
import com.taskflow.taskflow.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private TareaRepository tareaRepository; // Inyectamos el repositorio de tareas

    private boolean esAdmin(Principal principal) {
        if (principal == null)
            return false;
        return "admin@gmail.com".equals(principal.getName());
    }

    @GetMapping("/usuarios")
    public String listarUsuarios(Model model, Principal principal) {
        if (!esAdmin(principal)) {
            return "redirect:/dashboard";
        }

        // Obtenemos todos y filtramos para excluir al ADMIN (o puedes crear un método
        // en el repositorio)
        List<Usuario> listaUsuarios = usuarioRepository.findAll()
                .stream()
                .filter(u -> !"ROLE_ADMIN".equals(u.getRol()))
                .toList();

        List<Categoria> categoriaRepositoryAll = categoriaRepository.findAll();

        Map<Long, String> resumenCategoriasMap = new HashMap<>();

        for (Usuario u : listaUsuarios) {
            List<Tarea> tareasUsuario = tareaRepository.findByUsuarioId(u.getId());

            Map<String, Integer> conteoPorCat = new HashMap<>();

            for (Categoria cat : categoriaRepositoryAll) {
                conteoPorCat.put(cat.getNombre(), 0);
            }

            for (Tarea t : tareasUsuario) {
                if (t.getCategoria() != null) {
                    String nombreCat = t.getCategoria().getNombre();
                    conteoPorCat.put(nombreCat, conteoPorCat.getOrDefault(nombreCat, 0) + 1);
                }
            }

            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Integer> entry : conteoPorCat.entrySet()) {
                if (sb.length() > 0)
                    sb.append(" | ");
                sb.append(entry.getKey()).append(": ").append(entry.getValue());
            }

            resumenCategoriasMap.put(u.getId(), sb.length() > 0 ? sb.toString() : "Sin tareas");
        }

        model.addAttribute("listaUsuarios", listaUsuarios);
        model.addAttribute("resumenCategoriasMap", resumenCategoriasMap);
        return "admin/usuarios";
    }

    @GetMapping("/categorias")
    public String gestionarCategorias(Model model, Principal principal) {
        if (!esAdmin(principal)) {
            return "redirect:/dashboard";
        }
        List<Categoria> listaCategorias = categoriaRepository.findAll();
        model.addAttribute("listaCategorias", listaCategorias);
        return "admin/categorias";
    }

    @PostMapping("/categorias/crear")
    public String crearCategoria(@RequestParam("nombre") String nombre, Principal principal) {
        if (!esAdmin(principal)) {
            return "redirect:/dashboard";
        }
        Categoria nuevaCat = new Categoria();
        nuevaCat.setNombre(nombre);
        categoriaRepository.save(nuevaCat);
        return "redirect:/admin/categorias";
    }

    @PostMapping("/categorias/eliminar/{id}")
    public String eliminarCategoria(@PathVariable("id") Long id, Principal principal,
            org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        if (!esAdmin(principal)) {
            return "redirect:/dashboard";
        }

        try {
            boolean categoriaEnUso = tareaRepository.findAll()
                    .stream()
                    .anyMatch(t -> t.getCategoria() != null && t.getCategoria().getId().equals(id));

            if (!categoriaEnUso) {
                categoriaRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("mensajeExito", "¡Categoría eliminada con éxito!");
            } else {
                redirectAttributes.addFlashAttribute("mensajeError",
                        "No se puede eliminar la categoría porque está siendo utilizada por las tareas de los usuarios.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("mensajeError", "Ocurrió un error al intentar eliminar la categoría.");
        }

        return "redirect:/admin/categorias";
    }
}