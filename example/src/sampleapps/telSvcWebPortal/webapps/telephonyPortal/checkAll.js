<script language="JavaScript">
<!-- 	

	// Check or Uncheck all check boxes
	function checkAll(field, checked) 
	{
		debug( "checked="+checked );
		if (field.length && field.length > 1) 
		{
			debug( "field.length="+field.length );
			for (i = 0; i < field.length; i++) 
			{
				debug( "field["+i+"].checked="+field[i].checked );
				field[i].checked = checked;
			}
		}
		else 
		{
			debug( "field.checked="+field.checked );
			field.checked = checked;
		}
	}
// -->
</script>
