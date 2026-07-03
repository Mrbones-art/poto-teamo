using UnityEngine;

public class SelectorPorRaycast : MonoBehaviour
{
    public Color colorSeleccion = Color.yellow;

    private GameObject objetoSeleccionado;
    private Color colorOriginal;
    private Vector3 escalaOriginal;

    void Update()
    {
        if (Input.GetMouseButtonDown(0))
        {
            Debug.Log("Clic detectado");

            Ray rayo = Camera.main.ScreenPointToRay(Input.mousePosition);

            if (Physics.Raycast(rayo, out RaycastHit hit, 100f))
            {
                GameObject objeto = hit.collider.gameObject;
                Renderer rend = objeto.GetComponent<Renderer>();

                if (rend == null)
                {
                    Debug.Log("El objeto no tiene Renderer: " + objeto.name);
                    return;
                }

                if (objetoSeleccionado != null)
                {
                    Renderer rendAnterior = objetoSeleccionado.GetComponent<Renderer>();
                    rendAnterior.material.color = colorOriginal;
                    objetoSeleccionado.transform.localScale = escalaOriginal;
                }

                objetoSeleccionado = objeto;
                colorOriginal = rend.material.color;
                escalaOriginal = objeto.transform.localScale;

                rend.material.color = colorSeleccion;
                objeto.transform.localScale = escalaOriginal * 1.2f;

                Debug.Log("Seleccionado por Raycast: " + objeto.name);
            }
            else
            {
                Debug.Log("El rayo no golpeó ningún objeto");
            }
        }
    }
}