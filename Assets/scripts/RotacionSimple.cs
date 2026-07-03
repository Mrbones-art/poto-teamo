using UnityEngine;

public class RotacionSimple : MonoBehaviour
{
    public float velocidad = 30f;
    //designar eje de rotacion
    public enum EjeRotacion { X, Y, Z, Custom }
    public EjeRotacion ejeSeleccionado = EjeRotacion.Y;
    public Vector3 ejePersonalizado = Vector3.up;
    
    private Vector3 ejeActual;
    
    // variable ejecutada al inicio
    void Start()
    {
        ActualizarEje();
    }
    //actualizacion cada frame a base de temporizador
    void Update()
    {
        transform.Rotate(ejeActual * velocidad * Time.deltaTime);
    }
    
    //instrucciones sobre quue eje debe de rotar
    void ActualizarEje()
    {
        switch(ejeSeleccionado)
        {
            case EjeRotacion.X:
                ejeActual = Vector3.right;
                break;
            case EjeRotacion.Y:
                ejeActual = Vector3.up;
                break;
            case EjeRotacion.Z:
                ejeActual = Vector3.forward;
                break;
            case EjeRotacion.Custom:
                ejeActual = ejePersonalizado.normalized;
                break;
        }
    }
    
    
    void OnValidate()
    {
        ActualizarEje();
    }
}