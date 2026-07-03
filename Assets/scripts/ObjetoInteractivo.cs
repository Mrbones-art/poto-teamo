using UnityEngine;

public class ObjetoInteractivo : MonoBehaviour
{
    private Renderer rend;
    private Color colorOriginal;
    private Vector3 escalaOriginal;
    private bool seleccionado = false;

    // escala multiplicada
    public Color colorSeleccion = Color.yellow;
    [Range(0.1f, 2f)]
    public float escalaFactor = 0.8f; 
    
void Start()
{
   
    rend = GetComponent<Renderer>();
    
    
    if (rend == null)
    {
        rend = GetComponentInChildren<Renderer>();
    }
    
    
    if (rend == null)
    {
        Debug.LogError($"No Renderer found on {gameObject.name}! Add a MeshRenderer or SpriteRenderer.");
        enabled = false;
        return;
    }
    
    
    colorOriginal = rend.material.color;
    escalaOriginal = transform.localScale;
}
    // seleccion del mouse
    void OnMouseDown()
    {
        // en caso de que no detecte 
        if (rend == null) return;
        
        seleccionado = !seleccionado;

        if (seleccionado)
        {
            rend.material.color = colorSeleccion;
            transform.localScale = escalaOriginal * escalaFactor;
            Debug.Log("se ha Seleccionado: " + gameObject.name);
        }
        else
        {
            rend.material.color = colorOriginal;
            transform.localScale = escalaOriginal;
            Debug.Log("Deseleccionado: " + gameObject.name);
        }
    }
}