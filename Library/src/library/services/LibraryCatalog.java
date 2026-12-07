package library.services;

import java.util.List;
import java.util.stream.Collectors;

import library.exceptions.MaterialNotAvailableException;
import library.model.Material;

/** Stores the materials and offers searches over them. */
public class LibraryCatalog {

    private Repository<Material> materialRepo = new Repository<>();

    public void registerMaterial(Material m) {
        if (m == null) {
            throw new IllegalArgumentException("Material cannot be null");
        }
        if (!this.materialRepo.addElement(m.getId(), m)) {
            throw new IllegalArgumentException("A material with ID " + m.getId() + " already exists");
        }
    }

    public boolean deleteMaterial(String id) throws MaterialNotAvailableException {
        Material m = this.materialRepo.searchById(id);
        if (m != null && !m.isAvailable()) {
            throw new MaterialNotAvailableException("Cannot delete material while it is loaned out");
        }
        return this.materialRepo.deleteById(id);
    }

    public Material searchById(String id) {
        return this.materialRepo.searchById(id);
    }

    public List<Material> searchMaterials(String query) {
        if (query == null || query.isBlank()) {
            return this.obtainAllMaterials().stream()
                    .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                    .collect(Collectors.toList());
        }
        String text = query.trim().toLowerCase();
        return this.materialRepo.obtainAll().stream()
                .filter(m -> m.getTitle().toLowerCase().contains(text)
                        || m.getId().toLowerCase().contains(text)
                        || m.getType().toLowerCase().contains(text))
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }

    public List<Material> filterByAvailability(boolean available) {
        return this.materialRepo.obtainAll().stream()
                .filter(m -> m.isAvailable() == available)
                .sorted((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()))
                .collect(Collectors.toList());
    }

    public List<Material> obtainAllMaterials() {
        return this.materialRepo.obtainAll();
    }
}
